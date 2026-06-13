package com.naiterui.ehp.bs.doctor.controller;

import com.alibaba.fastjson.JSONArray;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DoctorRequest;
import com.drstrong.health.common.vo.DrOutpatientSimpleVO;
import com.drstrong.health.common.vo.doctor.CareerPermissionVO;
import com.drstrong.health.common.vo.doctor.DoctorCommonVO;
import com.drstrong.health.common.vo.doctor.DoctorHospitalNumberSourceVO;
import com.drstrong.health.order.model.request.DoctorQueryRequest;
import com.naiterui.ehp.bp.bo.doctor.DoctorWorkDetailBO;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.encypt.RSAUtil;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoCommonDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.request.DoctorReserveSettingRequest;
import com.naiterui.ehp.bs.doctor.request.DoctorUpdateConsultationTimeRequest;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.vo.*;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("user")
@Api(value = "医生个人信息相关接口", description = "医生个人信息相关接口[by:王泽浩]")
public class DoctorController {

    private static final Logger LOGGER = LoggerFactory.getLogger(DoctorController.class);

    @Autowired
    private IDoctorService doctorService;

    /**
     * 个人中心
     * DoctorController.center()
     *
     * @param doctorId 医生ID
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2016年1月13日
     * @since 1.0.0
     */
    @ResponseBody
    @RequestMapping("center")
    @ApiOperation(value = "根据医生ID获取详细信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<UserCenterVO> center(Long doctorId) throws BusinessException {

        LOGGER.info("个人中心 请求参数：doctorId = [{}]", doctorId);

        UserCenterVO vo = this.doctorService.getUserCenter(doctorId);

        return PublicService.returnResponseVO(vo);

    }

    /**
     * <根据医生ID获取详细信息>
     *
     * @param doctorId 医生id
     *
     * @return String <返回值描述>
     *
     * @Throws 异常信息
     * @History 2015-6-21 上午10:08:01 by guoyongxiang
     */
    @ResponseBody
    @RequestMapping("detail")
    @ApiOperation(value = "根据医生ID获取详细信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query")})
    public ResponseVO<DoctorVO> detail(Long doctorId, @RequestParam(value = "stagingFlag", required = false, defaultValue = "0") Integer stagingFlag) throws BusinessException {

        LOGGER.info("根据医生ID获取详细信息 请求参数：doctorId = [{}] , stagingFlag =[{}]", doctorId, stagingFlag);

        DoctorVO vo = this.doctorService.getDoctor(doctorId, YesNoEnum.isYes(stagingFlag));

        return PublicService.returnResponseVO(vo);

    }

    /**
     * <根据医生ID获取工作详细信息>
     *
     * @param doctorId 医生id
     *
     * @return String <返回值描述>
     *
     * @Throws 异常信息
     * @History 2015-6-21 上午10:08:01 by guoyongxiang
     */
    @ResponseBody
    @RequestMapping("workDetail")
    @ApiOperation(value = "根据医生ID获取工作详细信息", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<DoctorWorkDetailBO> workDetail(Long doctorId) throws BusinessException {

        LOGGER.info("根据医生ID获取工作详细信息 请求参数：doctorId = [{}]", doctorId);

        DoctorWorkDetailBO vo = this.doctorService.workDetail(doctorId);

        return PublicService.returnResponseVO(vo);

    }

    /**
     * 修改医生信息(不包含医生资质上传)
     *
     * @param doctorParaRequestVO
     * @param verifyCode
     *
     * @return String <返回值描述>
     *
     * @throws BusinessException
     * @History 2015-6-21 上午10:16:37 by guoyongxiang
     */
    @ResponseBody
    @RequestMapping("save")
    @ApiOperation(value = "修改医生信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "verifyCode", value = "验证码", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "password", value = "密码", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "delType", value = "删除参数类型 1-擅长, 2-个人简介, 3-个人公告，4-出诊时间", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<Void> save(DoctorParaRequestVO doctorParaRequestVO, String verifyCode, String password,
                                 @RequestParam(required = false) Integer delType) throws BusinessException {

        LOGGER.info("修改医生信息 请求参数：doctorParaRequestVO = [{}], verifyCode = [{}], password = [{}], delType = [{}]", doctorParaRequestVO, verifyCode,
                password, delType);

        Long doctorId = doctorParaRequestVO.getDoctorId();

        if (doctorId == null) {
            LOGGER.error("医生ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        if (password != null) {
            try {
                password = password.replaceAll(" ", "+");
                password = RSAUtil.decryptByPrivateKey(password);
            } catch (Exception e) {
                LOGGER.error("修改医生信息解密失败,doctorId={}", doctorId, e);
                throw new BusinessException(ExceptionCodes.FAILED, e);
            }
            password = password.trim();
        }

        this.doctorService.saveDoctor(doctorParaRequestVO, verifyCode, password, delType);

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 个人资料提交(资质信息必传)
     * DoctorController.saveBase()
     *
     * @param doctorParaRequestVO 医生对象参数
     *
     * @return
     *
     * @Date 2016年2月27日
     * @since 2.2.0
     */
    @ResponseBody
    @RequestMapping("saveBase")
    @ApiOperation(value = "个人资料提交", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<Void> saveBase(DoctorParaRequestVO doctorParaRequestVO) throws BusinessException {

        LOGGER.info("个人资料提交 请求参数：doctorParaRequestVO = [{}]", doctorParaRequestVO);

        // 校验参数
        doctorParaRequestVO.validator();

        this.doctorService.saveDoctorBase(doctorParaRequestVO);

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);

    }

    /**
     * <获取医生认证信息>
     * <详细描述>
     *
     * @param doctorId 医生id
     *
     * @return String <返回值描述>
     *
     * @Throws 异常信息
     * @History 2015年6月24日 下午7:29:12 by chenlin
     */
    @ResponseBody
    @RequestMapping("authData")
    @ApiOperation(value = "根据医生ID获取医生资质信息,工作证,职业资格证等信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<DoctorAuthVO> authData(Long doctorId) throws BusinessException {

        LOGGER.info("获取医生认证信息 请求参数：doctorId = [{}]", doctorId);

        DoctorAuthVO auth = this.doctorService.getDoctorAuthByDoctorId(doctorId, true);

        return PublicService.returnResponseVO(auth);

    }

    @ResponseBody
    @GetMapping("sendPatientSendCondition")
    @ApiOperation(value = "提醒患者发送病情", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<Void> sendPatientSendCondition(Long doctorId,Long patientId){
        this.doctorService.sendPatientSendCondition(doctorId,patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ResponseBody
    @GetMapping("whetherAuthorizeAssistent")
    @ApiOperation(value = "医生是否授权医助", httpMethod = "GET")
    public ResponseVO<Boolean> whetherAuthorizeAssistent(Long doctorId) throws BusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,doctorService.whetherAuthorizeAssistent(doctorId));
    }

    @ResponseBody
    @GetMapping("invite/patient/authorize/assistant")
    @ApiOperation(value = "邀请患者授权医助", httpMethod = "GET")
    public ResponseVO<Void> invitePatientAuthorizeAssistant(Long doctorId,Long patientId) throws BusinessException {
        LOGGER.info("邀请患者授权医助 请求参数：doctorId = {},patientId = {}", doctorId,patientId);
        doctorService.invitePatientAuthorizeAssistant(doctorId,patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @GetMapping("bindingCount")
    @ApiOperation("查询医生绑定bd-ucUserId")
    @ResponseBody
    public Long bindingCount(@RequestParam("doctorId") Long doctorId){
        return doctorService.bindingCount(doctorId);
    }

    @GetMapping("queryUcUserInfoId")
    @ApiOperation("查询医生绑定BD用户中心id")
    @ResponseBody
    Map<Long,Long> queryUcUserInfoId(@RequestParam("doctorIdList") List<Long> doctorIdList){
        return doctorService.queryUcUserInfoId(doctorIdList);
    }

    @ResponseBody
    @RequestMapping("saveRegisterLimit")
    @ApiOperation(value = "设置预约限号阈值接口", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "registerLimit", value = "限号阈值", required = true, dataType = "integer", paramType = "query")
    })
    public ResponseVO<Void> saveRegisterLimit(@RequestParam("doctorId") Long doctorId,
                                              @RequestParam("registerLimit") Integer registerLimit) {
        doctorService.updateRegisterLimit(doctorId, registerLimit);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ResponseBody
    @RequestMapping("saveRegisterFlag")
    @ApiOperation(value = "保存预约挂号开关接口", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "registerFlag", value = "预约挂号开关:0-开，1-关", required = true, dataType = "integer", paramType = "query")
    })
    public ResponseVO<Void> saveRegisterFlag(@RequestParam("doctorId") Long doctorId,
                                             @RequestParam("registerFlag") Integer registerFlag) {
        doctorService.updateRegisterFlag(doctorId, registerFlag);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ResponseBody
    @RequestMapping("saveConsultationTime")
    @ApiOperation(value = "医生线下出诊时间修改接口", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<Void> saveConsultationTime(DoctorUpdateConsultationTimeRequest request) {
        doctorService.updateConsultationTime(request);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ResponseBody
    @RequestMapping("saveReserveSetting")
    @ApiOperation(value = "医生线下出诊信息设置", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<Void> saveReserveSetting(@RequestBody DoctorReserveSettingRequest request) {
        doctorService.saveReserveSetting(request);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @GetMapping("getReserveAndNum")
    @ApiOperation("获取预约开关状态和限号数量")
    @ResponseBody
    public Result<ReserveFlagAndNumVO> getReserveFlagAndNum(@RequestParam("doctorId") Long doctorId) {
        return Result.success(doctorService.getReserveFlagAndNum(doctorId, 0));
    }

    @GetMapping("checkReserve")
    @ApiOperation("检查预约状态开关")
    @ResponseBody
    public Result<Void> checkReserve(@RequestParam("doctorId") Long doctorId){
        doctorService.checkReserve(doctorId);
        return Result.success();
    }

    @GetMapping("checkReserveFlag")
    @ApiOperation("检查预约状态开关（新）")
    @ResponseBody
    public Result<Boolean> checkReserveFlag(@RequestParam("doctorId") Long doctorId){
        return Result.success(doctorService.checkReserveFlag(doctorId));
    }

    @PostMapping("checkReserveFlag/batch")
    @ApiOperation("批量检查预约状态开关（新）")
    @ResponseBody
    public Result<List<DrOutpatientSimpleVO>> batchCheckReserveFlag(@RequestBody DrOutpatientInfoCommonDTO dto){
        return Result.success(doctorService.batchCheckReserveFlag(dto));
    }

    @GetMapping("isOpenReserve")
    @ApiOperation("校验复诊预约开关")
    @ResponseBody
    public Result<Boolean> isOpenReserve(@RequestParam("doctorId") Long doctorId){
        return Result.success(doctorService.isOpenReserve(doctorId));
    }

    @GetMapping("getDoctorInfoByName")
    @ApiOperation("根据医生ID获取医生信息")
    @ResponseBody
    public ResponseVO<List<DoctorInfoVO>> getDoctorInfoByName(@RequestParam("name") String name) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, doctorService.getDoctorInfoByName(name));
    }

    @PostMapping("getDoctorInfoByIds")
    @ApiOperation("根据医生ID获取医生信息")
    @ResponseBody
    public ResponseVO<List<DoctorInfoVO>> getDoctorInfoByIds(@RequestBody DoctorQueryRequest doctorQueryRequest) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, doctorService.getDoctorInfoByIds(doctorQueryRequest.getDoctorIds()));
    }

    @PostMapping("getDoctorInfoByNameV2")
    @ApiOperation("根据医生名称获取医生信息（精确查询）")
    @ResponseBody
    public ResponseVO<List<DoctorInfoVO>> getDoctorInfoByIdName(@RequestBody DoctorQueryRequest doctorQueryRequest) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, doctorService.getDoctorInfoByNameV2(doctorQueryRequest));
    }

    @GetMapping("getDoctorHospitalSetting")
    @ApiOperation("根据医生id 获取医生所在医院配置")
    @ResponseBody
    public Result<DoctorHospitalNumberSourceVO> queryHospitalNumberSourceSetting(@RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId, @RequestParam(value = "doctorId",required = false) Long doctorId) {
        return Result.success(doctorService.queryHospitalNumberSourceSetting(ucDoctorId,doctorId));
    }

    @GetMapping("getDoctorHospitalSettingByHospitalId")
    @ApiOperation("根据医院id 获取医院配置")
    @ResponseBody
    public Result<DoctorHospitalNumberSourceVO> queryHospitalNumberSourceSettingByHospitalId(@RequestParam("hospitalId") Long hospitalId) {
        return Result.success(doctorService.queryHospitalNumberSourceSettingByHospitalId(hospitalId));
    }

    @PostMapping("/page")
    @ApiOperation(value = "查询医生信息")
    @ResponseBody
    public Result<PageResult<DoctorCommonVO>> queryDoctorPage(@RequestBody @Valid DoctorRequest doctorRequest) {
        return Result.success(doctorService.queryDoctorPage(doctorRequest));
    }
    @GetMapping("getDoctorIdAndNameByHospAndDepart")
    @ApiOperation("根据医院科室ID获取医生ID,NAME")
    @ResponseBody
    public JSONArray getDoctorIdAndNameByHospAndDepart(@RequestParam("departmentId") Long departmentId , @RequestParam("hospitalId") Long hospitalId) {
        return doctorService.getDoctorIdAndNameByHospAndDepart(departmentId,hospitalId);
    }
    @GetMapping("getHospitalName")
    @ApiOperation("根据医院ID获取医院名字,NAME")
    @ResponseBody
    public String getHospitalNameById(@RequestParam("hospitalId") Long hospitalId) {
        return doctorService.getHospitalName(hospitalId);
    }
    @GetMapping("getDepartmentName")
    @ApiOperation("根据科室ID获取科室名字,NAME")
    @ResponseBody
    public String getDepartmentNameById(@RequestParam("departmentId") Long departmentId) {
        return doctorService.getDepartmentName(departmentId);
    }
    @ApiModelProperty("根据医生ucId获取医生基本信息")
    @GetMapping("getDoctorInfos")
    @ResponseBody
    public JSONArray selectDoctorInfoByUcUserId(@RequestParam("ownerIdList") List<Long> ownerIdList){
        return doctorService.selectDoctorInfoById(ownerIdList);
    }

    @ApiOperation(value = "获取医生职业权限集合", httpMethod = "GET")
    @GetMapping("careerPermissionInfo")
    @ResponseBody
    public Result<CareerPermissionVO> getCareerPermissionInfo() {
        return Result.success(doctorService.getCareerPermissionInfo());
    }
}
