package com.naiterui.ehp.bs.doctor.controller.inner;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.constant.SwaggerTag;
import com.drstrong.health.common.dto.DoctorCooperationStatusDTO;
import com.drstrong.health.common.dto.doctor.DrOutpatientInfoListDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DoctorHospitalMappingRequest;
import com.drstrong.health.common.request.DoctorRequest;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.vo.DrOutpatientInfoVO;
import com.drstrong.health.finance.model.request.policy.DoctorPolicyListRequest;
import com.drstrong.health.finance.model.response.policy.DoctorPolicyListResponse;
import com.drstrong.health.common.vo.doctor.*;
import com.drstrong.health.common.vo.doctor.DoctorCommonVO;
import com.naiterui.ehp.bp.bo.doctor.AuthorizeAssistentBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorCityInfo;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolParam;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;
import com.naiterui.ehp.bs.doctor.constants.DoctorConstants;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.ImFeignClient;
import com.naiterui.ehp.bs.doctor.request.BankCardRequest;
import com.naiterui.ehp.bs.doctor.service.*;
import com.naiterui.ehp.bs.doctor.service.config.DoctorConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalDoctorInfoService;
import com.naiterui.ehp.bs.doctor.vo.*;
import com.naiterui.ehp.bs.doctor.vo.BankCardVO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.codec.Charsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.List;
import java.util.Map;
import java.util.Set;


@Validated
@RestController
@RequestMapping("/inner/doctor")
public class InnerDoctorController {

    private static Logger LOGGER = LoggerFactory.getLogger(InnerDoctorController.class);

    @Autowired
    private IDoctorService doctorService;
    @Resource
    DoctorConfigService doctorConfigService;
    @Autowired
    private ImFeignClient imFeignClient;
    @Autowired
    private IDrPatientRemarkService drPatientRemarkNameService;
    @Autowired
    private DrAuthorizeSignService drAuthorizeSignService;
    @Autowired
    private DrBusinessSwitchService drBusinessSwitchService;
    @Autowired
    private IIndexService indexService;
    @Autowired
    private IBankCardService bankCardService;
    @Resource
    private CooperationHospitalDoctorInfoService cooperationHospitalDoctorInfoService;
    @Resource
    private HospitalDoctorMappingService hospitalDoctorMappingService;
    @Resource
    private IMedicationBoxService medicationBoxService;
    @Resource
    private DrOutpatientInfoService drOutpatientInfoService;

    @GetMapping("/{doctorId}/{status}")
    public ResponseVO<Void> accountStatus(@PathVariable("doctorId") Long doctorId,
                                          @PathVariable("status")
                                          @Max(value = 1, message = "状态不正确")
                                          @Min(value = 0, message = "状态不正确") Integer status,
                                          @RequestHeader("operator") String operator) {
        try {
            operator = URLDecoder.decode(operator, Charsets.UTF_8.name());
        } catch (UnsupportedEncodingException ignored) {
        }
        LOGGER.info("修改医生状态 请求参数：doctorId = {}, status = {} operator = {}", doctorId, status, operator);
        doctorService.updateAccountStatus(doctorId, status, operator);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    @ApiOperation(value = "更新医生合作信息",tags = SwaggerTag.FEAT_RECOMMEND_OF_DATA_ANALYSE)
    @PostMapping("/updateByDoctorCooperationStatusDTO")
    public ResponseVO<String> updateByDoctorCooperationStatusDTO(@RequestBody DoctorCooperationStatusDTO dto){
        return PublicService.returnResponseVO(doctorService.updateByDoctorCooperationStatusDTO(dto));
    }

    /**
     * 修改医生授权医助状态
     * @param authorizeAssistentBO
     * @return
     */
    @PostMapping("/modify/authorize/assistent")
    public ResponseVO<Boolean> authorizeAssistent(@RequestBody AuthorizeAssistentBO authorizeAssistentBO){
        Boolean authChanged = doctorService.authorizeAssistent(authorizeAssistentBO);
        if(authChanged){
            //发送给医助状态变更
            ThreadPoolUtil.execute(()-> imFeignClient.modifyMessageToAssistant(authorizeAssistentBO.getDoctorId(),null,authorizeAssistentBO.getIsAuthorize(), HeaderConstant.HEADER_ORIGIN_DOCTOR_APP));
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,authChanged);
    }

    /**
     * 获取医生的患者
     * @param doctorId
     * @return
     */
    @GetMapping("/patient")
    public ResponseVO<List<Long>> getDoctorPatient(Long doctorId){
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,doctorService.getDoctorPatient(doctorId));
    }
    /**
     * 根据用户中心id获取医生的患者的备注名
     *
     * @param ucDoctorId
     * @param ucPatientIds
     * @return
     */
    @PostMapping("/patient/remark/info")
    public CommonResponse<List<PatientRemarkNameVO>> getDoctorPatientRemarkInfo(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestBody List<Long> ucPatientIds){
        return drPatientRemarkNameService.getDoctorPatientRemarkInfo(ucDoctorId, ucPatientIds);
    }


    @ApiOperation(value = "是否签名授权")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query")})
    @GetMapping("/ifAuthorizeSign")
    public ResponseVO<Boolean> ifAuthorizeSign(Long doctorId) throws BusinessException {
        Assert.notNull(doctorId);
        Integer authorizeSign = drAuthorizeSignService.getAuthorizeSign(doctorId);
        if(authorizeSign.equals(DoctorConstants.NO_AUTHORIZATION_SIGN)){
            return PublicService.returnResponseVO(false);
        }
        return PublicService.returnResponseVO(true);

    }

    /**
     * 获取医生的互联网医院
     *
     * @param doctorId
     * @return
     */
    @ApiOperation(value = "获取医生的互联网医院")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query")})
    @GetMapping("/agencyId")
    public ResponseVO<Integer> getDoctorAgencyId(@RequestParam("doctorId") Long doctorId){
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,doctorService.getDoctorAgencyId(doctorId));
    }

    /**
     * 获取医生的互联网医院
     *
     * @param doctorId
     * @return
     */
    @ApiOperation(value = "获取医生的互联网医院")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query")})
    @GetMapping("/agencyId/byUcDoctorId")
    public ResponseVO<Integer> getDoctorAgencyIdByUcDoctorId(@RequestParam("ucDoctorId") Long ucDoctorId){
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,doctorService.getDoctorAgencyIdByUcUserId(ucDoctorId));
    }

    /**
     * 医生药房备注开关状态
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/switch/pharmacy-remark/status")
    public ResponseVO<Integer> getPharmacyRemarkSwitchStatus(@RequestParam("ucDoctorId") Long ucDoctorId) throws BusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, drBusinessSwitchService.getPharmacyRemarkSwitchStatus(ucDoctorId));
    }

    /**
     * 医生锦旗开关和评价模块开关： key: pennant  evaluation
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/switch/evaluation/status")
    public ResponseVO<Map<String, Integer>> getEvaluationAndPennantSwitchStatus(@RequestParam("ucDoctorId") Long ucDoctorId) throws BusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,drBusinessSwitchService.getEvaluationAndPennantSwitchStatus(ucDoctorId));
    }

    /**
     * 修改医生锦旗和评价模块开关状态： key: pennant  evaluation
     *
     * @param ucDoctorId
     * @param switchType 2 锦旗  3 评价
     * @return
     */
    @PostMapping("/switch/evaluation/update")
    public ResponseVO<Boolean> updateEvaluationSwitch(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                       @RequestParam("switchType") Integer switchType,
                                                       @RequestParam("switchStatus") Integer switchStatus) throws BusinessException {
        AssertUtils.notTrue(DoctorConstants.DR_BUSINESS_PENNANT != switchType
                && DoctorConstants.DR_BUSINESS_EVALUATE != switchType, "类型不匹配：switchType=" + switchType);
        Boolean result = drBusinessSwitchService.updateDoctorBusinessSwitchStatus(ucDoctorId, switchType, switchStatus);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, result);
    }

    /**
     * 获取二维码链接【销售端获取医生二维码，码中来源记为BD】
     */
    @RequestMapping("/spreadCodeUrl")
    public ResponseVO<String> getSpreadCodeUrl(@RequestParam("doctorId") Long doctorId, Integer role) throws Exception {
        String url = indexService.getSpreadCodeUrlByDoctorId(doctorId,role);
        LOGGER.info("获取到spreadCodeUrl={},doctorId={},role={}", url, doctorId, role);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, url);
    }

    @ApiOperation(value = "是否绑定银行卡")
    @GetMapping("/isBindBankCard")
    public ResponseVO<Boolean> isBindBankCard(@RequestParam("doctorId") Long doctorId) throws BusinessException {
        List<BankCardVO> bankCardVOList = bankCardService.bankcardList(doctorId);
        if (CollectionUtils.isEmpty(bankCardVOList)) {
            return PublicService.returnResponseVO(false);
        }
        return PublicService.returnResponseVO(true);
    }

    /**
     * 获取银行卡信息
     */
    @GetMapping("/bankcard/info")
    public ResponseVO<InnerBankCardInfoVO> bankcardInfo(@RequestParam("bankCardId") Long bankCardId, @RequestParam("doctorId") Long doctorId) {
        LOGGER.info("bankcardInfo inner info ; bankCardId={}，doctorId={}", bankCardId, doctorId);
        BankCardInfoVO bankCardInfoVO = bankCardService.bankcardInfo(bankCardId, doctorId);
        InnerBankCardInfoVO innerBankCardInfoVO = BeanUtil.toBean(bankCardInfoVO, InnerBankCardInfoVO.class);
        return PublicService.returnResponseVO(innerBankCardInfoVO);
    }

    /**
     * 修改银行卡（CMS）
     */
    @PostMapping("/bankcard/cms/save")
    public ResponseVO<Void> saveBankCardForCms(@RequestBody BankCardRequest bankCardRequest) {
        LOGGER.info("saveBankCard info ; bankCardRequest={}", bankCardRequest);
        bankCardService.saveBankCardForCms(bankCardRequest);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 分页获取医生ucId
     */
    @PostMapping("/valid/get")
    public Result<PageResult<Long>> getValid(@RequestBody PageRequestDTO pageRequestDTO) {
        LOGGER.info("分页获取医生ucId:{}", pageRequestDTO);
        return Result.success(doctorService.getValid(pageRequestDTO));
    }


    @ApiOperation(value = "是否绑定国家医保编码")
    @GetMapping("/isBindMedicalCode")
    public Result<Boolean> isBindMedicalCode(@RequestParam("doctorId") Long doctorId) throws BusinessException {
        return Result.success(doctorService.isBindMedicalCode(doctorId));
    }

    /**
     * 根据医生id 获取所属医院的id和城市信息
     *
     * @author liuqiuyi
     * @date 2023/4/24 17:08
     */
    @GetMapping("/city/query")
    public ResponseVO<DoctorCityInfo> queryDoctorCityInfoById(Long doctorId, Long ucDoctorId) {
        return PublicService.returnResponseVO(doctorService.queryDoctorCityInfoById(doctorId, ucDoctorId));
    }

    /**
     * 根据医生id 批量获取所属医院的id和城市信息
     *
     * @author liuqiuyi
     * @date 2023/4/24 17:08
     */
    @PostMapping("/city/list")
    public ResponseVO<List<DoctorCityInfo>> listDoctorCityInfoById(@RequestBody Set<Long> ucDoctorIds) {
        return PublicService.returnResponseVO(doctorService.listDoctorCityInfoById(ucDoctorIds));
    }

    /**
     * 获取医生绑定的BD信息
     * @param doctorId
     * @return
     */
    @GetMapping("/getDoctorBindBdByDoctorId")
    public ResponseVO<InnerBindBdInfoVO> getDoctorBindBdByDoctorId(@RequestParam("doctorId") Long doctorId) {
        return PublicService.returnResponseVO(doctorService.getDoctorBindBdByDoctorId(doctorId));
    }

    @PostMapping("/filterNoOpenSwitchDoctorIdList")
    @ApiOperation(value = "筛选出诊时间未设置且复诊预约开关未打开的医生id")
    public CommonResponse<List<Long>> filterNoOpenSwitchDoctorIdList(@RequestParam("doctorIdList") List<Long> doctorIdList) {
        return CommonResponse.success(doctorService.filterNoOpenSwitchDoctorIdList(doctorIdList));
    }

    @PostMapping("/pool/list")
    @ApiOperation(value = "医生池列表")
    public Result<PageResult<DoctorPoolVO>> getDoctorPoolList(@RequestBody @Valid DoctorPoolParam doctorPoolParam) {
        return Result.success(doctorService.getDoctorPoolList(doctorPoolParam));
    }

    @PostMapping("/certifiedDoctorInfoListPage")
    @ApiOperation(value = "医生列表分页")
    public Result<PageResult<DoctorPolicyListResponse>> getCertifiedDoctorInfoListPage(@RequestBody DoctorPolicyListRequest request) {
        return Result.success(doctorService.getCertifiedDoctorInfoListPage(request));
    }

    @PostMapping("/certifiedDoctorInfoList")
    @ApiOperation(value = "医生列表")
    public Result<List<DoctorPolicyListResponse>> getCertifiedDoctorInfoList(@RequestBody DoctorPolicyListRequest request) {
        return Result.success(doctorService.getCertifiedDoctorInfoList(request));
    }

    @Deprecated
    @GetMapping("/getDoctorHospitalSetting")
    @ApiOperation("根据医生id 获取医生所在医院配置")
    public Result<DoctorHospitalNumberSourceVO> queryHospitalNumberSourceSetting(@RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId, @RequestParam(value = "doctorId",required = false) Long doctorId) {
        return Result.success(doctorService.queryHospitalNumberSourceSetting(ucDoctorId,doctorId));
    }

    @GetMapping("/getDoctorHospitalSettingByHospitalId")
    @ApiOperation("根据医院id 获取医院配置")
    public Result<DoctorHospitalNumberSourceVO> queryHospitalNumberSourceSettingByHospitalId(@RequestParam(value = "hospitalId") Long hospitalId) {
        return Result.success(doctorService.queryHospitalNumberSourceSettingByHospitalId(hospitalId));
    }

    @GetMapping("/getCooperationDepartment")
    @ApiOperation("根据医院ID和医生ID 获取合作医院科室信息")
    public Result<CooperationHospitalVO> queryCooperationHospitalDepartment(@RequestParam(value = "hospitalId") Long hospitalId, @RequestParam(value = "doctorId") Long doctorId) {
        return Result.success(cooperationHospitalDoctorInfoService.queryCooperationHospitalDepartment(hospitalId,doctorId));
    }

    @Deprecated
    @GetMapping("/getCooperationDoctor")
    @ApiOperation("根据医生ID获取医院的医生ID")
    public Result<String> queryHospitalDoctorId(@RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId, @RequestParam(value = "doctorId",required = false) Long doctorId) {
        return Result.success(hospitalDoctorMappingService.queryHospitalDoctorId(ucDoctorId,doctorId), ResultStatus.SUCCESS.getMessage());
    }

    @GetMapping("/getCooperationDoctor/hospitalId")
    @ApiOperation("根据医生ID获取医院的医生ID")
    public Result<String> queryHospitalDoctorIdByHospitalId(@RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                @RequestParam(value = "doctorId", required = false) Long doctorId,
                                                @RequestParam(value = "hospitalId", required = false) Long hospitalId) {
        return Result.success(hospitalDoctorMappingService.queryHospitalDoctorIdByHospitalId(ucDoctorId,doctorId, hospitalId), ResultStatus.SUCCESS.getMessage());
    }

    @GetMapping("/getCooperationDepartmentList")
    @ApiOperation("根据医院ID获取合作医院科室信息")
    public Result<List<CooperationHospitalVO>> queryCooperationDepartmentList(@RequestParam(value = "hospitalId") Long hospitalId) {
        return Result.success(cooperationHospitalDoctorInfoService.queryCooperationDepartmentList(hospitalId));
    }

    @GetMapping("/getCooperationDoctorList")
    @ApiOperation("根据医院ID和科室id获取合作医院医生信息")
    public Result<List<CooperationDoctorlVO>> queryCooperationDoctorList(@RequestParam(value = "hospitalId") Long hospitalId, @RequestParam(value = "departmentId") Long departmentId) {
        return Result.success(cooperationHospitalDoctorInfoService.queryCooperationDoctorList(hospitalId,departmentId));
    }

    @PostMapping("/page")
    @ApiOperation(value = "查询医生信息")
    public Result<PageResult<DoctorCommonVO>> queryDoctorPage(@RequestBody @Valid DoctorRequest doctorRequest) {
        return Result.success(doctorService.queryDoctorPage(doctorRequest));
    }

    @PostMapping("/hospitalMapping")
    @ApiOperation(value = "查询金华医院映射信息")
    public Result<List<DoctorHospitalMappingVO>> queryDoctorHospitalMapping(@RequestBody DoctorHospitalMappingRequest doctorRequest) {
        return Result.success(doctorService.queryDoctorHospitalMapping(doctorRequest));
    }

    @GetMapping("/getHospitalName")
    @ApiOperation("根据医院ID获取医院名字,NAME")
    public Result<String> getHospitalNameById(@RequestParam("hospitalId") Long hospitalId) {
        return Result.success(doctorService.getHospitalName(hospitalId), ResultStatus.SUCCESS.getMessage());
    }

    @PostMapping("/getMedicationAddedBoolNewByDoctor")
    @ApiOperation("获取医生协定方是否添加常用药品")
    public ResponseVO<Map<String, Boolean>> getMedicationAddedBoolNewByDoctor(@RequestParam("doctorId") Long doctorId) {
        return PublicService.returnResponseVO(medicationBoxService.getMedicationBoxByDoctor(doctorId));
    }

    @PostMapping("/getProjectInfo")
    @ApiOperation("获取医生活动信息")
    public Result<List<ProjectInfoVO>> getProjectInfo(@RequestParam("ucUserId") Long ucUserId, @RequestParam("role") Integer role) throws Exception {
        return Result.success(indexService.getProjectInfo(ucUserId, role));
    }

    @GetMapping("/queryHospitalPushFollowup")
    @ApiOperation("根据医生id 获取医院是否推送")
    public Result<Boolean> queryHospitalPushFollowup(@RequestParam(value = "ucDoctorId") Long ucDoctorId) {
        return Result.success(doctorService.queryHospitalPushFollowup(ucDoctorId));
    }

    @PostMapping("/drOutpatient/list")
    @ApiOperation("通用查询坐诊机构列表接口")
    public Result<List<DrOutpatientInfoVO>> commonListOutpatientInfo(@RequestBody DrOutpatientInfoListDTO dto) {
        return Result.success(drOutpatientInfoService.commonListOutpatientInfo(dto));
    }

    @GetMapping("/queryDoctorConsultGuideContent")
    @ApiOperation("查询医生咨询指引内容")
    public Result<String> queryDoctorConsultGuideContent(@RequestParam(value = "doctorId", required = false) Long doctorId,
                                                         @RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId) {
        return Result.success(doctorConfigService.queryDoctorConsultGuideContent(doctorId, ucDoctorId), ResultStatus.SUCCESS.getMessage());
    }

    @GetMapping("/queryDoctorConsultGuideContent-to-list")
    @ApiOperation("查询医生咨询指引内容,和queryDoctorConsultGuideContent方法一致,但是有些老服务中必须要用ResponseVO接收")
    public ResponseVO<String> queryDoctorConsultGuideContentToList(@RequestParam(value = "doctorId", required = false) Long doctorId,
                                                         @RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId) {
        return PublicService.returnResponseVO(doctorConfigService.queryDoctorConsultGuideContent(doctorId, ucDoctorId));
    }

    @GetMapping("/queryDoctorPhoneConsultGuideContent")
    @ApiOperation("查询医生电话咨询指引内容")
    public Result<String> queryDoctorPhoneConsultGuideContent(@RequestParam(value = "doctorId", required = false) Long doctorId,
                                                              @RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId) {
        return Result.success(doctorConfigService.queryDoctorPhoneConsultGuideContent(doctorId, ucDoctorId), ResultStatus.SUCCESS.getMessage());
    }

    @GetMapping("/queryDoctorVideoConsultGuideContent")
    @ApiOperation("查询医生视频咨询文案内容")
    Result<String> queryDoctorVideoConsultGuideContent(@RequestParam(value = "doctorId", required = false) Long doctorId,
                                                       @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId){
        return Result.success(doctorConfigService.queryDoctorVideoConsultGuideContent(doctorId, ucDoctorId), ResultStatus.SUCCESS.getMessage());
    }


}
