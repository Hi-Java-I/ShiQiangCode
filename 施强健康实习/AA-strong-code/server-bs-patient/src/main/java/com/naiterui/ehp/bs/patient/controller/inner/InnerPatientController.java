/**
 * 
 */
package com.naiterui.ehp.bs.patient.controller.inner;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.patient.*;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.FillHealthInfoMqMsg;
import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.drstrong.health.common.request.QueryDoctorRequest;
import com.drstrong.health.common.request.SendWorkOrderRequest;
import com.drstrong.health.common.response.RecommendDoctorResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.imapi.domain.vo.CreateGroupVO;
import com.naiterui.ehp.bp.bo.patient.PatientBO;
import com.naiterui.ehp.bp.bo.patient.RequireReplyTemplateMsgBO;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.ehp.bp.domain.pool.PatientPoolParam;
import com.naiterui.ehp.bp.domain.pool.PatientPoolVO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.patient.dao.IPatientPersonDoctorDao;
import com.naiterui.ehp.bs.patient.dto.recommend.LatestPrescriptionDoctorDTO;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IPatientDoctorService;
import com.naiterui.ehp.bs.patient.service.IPatientMybatisService;
import com.naiterui.ehp.bs.patient.service.IPatientProfileService;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.inner.InnerPatientVO;
import com.naiterui.ehp.bs.patient.vo.parameters.BindDoctorRequest;
import com.naiterui.ehp.bs.patient.vo.parameters.BindDoctorVO;
import com.naiterui.ehp.bs.patient.vo.parameters.ChangeBindDoctorRequest;
import com.naiterui.ehp.bs.patient.vo.patient.PatientVO;
import com.naiterui.ehp.bs.patient.vo.requestparam.PatientRegisterDTO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 患者信息
 * @author guoyongxiang
 * @since 2.11.0
 */
@RequestMapping("inner/patient")
@RestController
public class InnerPatientController {

    private static final Logger LOGGER = LoggerFactory.getLogger(InnerPatientController.class);

    @Autowired
    private IPatientService patientService;

    @Autowired
    private IPatientPersonDoctorDao patientPersonDoctorDao;

    @Autowired
    private IPatientProfileService patientProfileService;

    @Autowired
    private IPatientDoctorService patientDoctorService;

    @Resource
    IPatientMybatisService patientMybatisService;

    /**
     * 根据unionId查询患者信息
     * InnerPatientController.getPaientInfo()
     * @Author guoyongxiang
     * @Date 2017年9月19日
     * @since 2.11.0
     * @param unionId
     * @return
     */
    @RequestMapping("info")
    public ResponseVO<InnerPatientVO> getPaientInfo(String unionId, Long patientId) {
        InnerPatientVO patientVO = this.patientService.getPatientById(unionId, patientId);
        return PublicService.returnResponseVO(patientVO);
    }

    /**
     * 获取患者用户信息
     * InnerPatientController.getBaseInfo()
     * @Author fangguanhong
     * @Date 2017年11月24日
     * @since 1.0.0
     * @param patientId
     * @return
     * @throws PatientBusinessException
     * @throws Exception
     */
    @RequestMapping("base")
    public ResponseVO<PatientBO> getBaseInfo(Long patientId) throws PatientBusinessException {
        // 参数校验
        if (patientId == null) {
            LOGGER.error("inner patient base ERROR ; illegal param : patientId is null");
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        LOGGER.info("inner patient base SUCCESS ; patientId {}", patientId);
        PatientVO patientVo = this.patientService.getPatientBaseInfo(patientId);
        PatientBO patientBO = new PatientBO();
        BeanUtils.copyProperties(patientVo, patientBO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientBO);
    }

    @RequestMapping("get-patient")
    public ResponseVO<Patient> getPatient(@RequestParam("patientId") Long patientId)   {
        // 参数校验
        if (patientId == null) {
            LOGGER.error("inner patient base ERROR ; illegal param : patientId is null");
            PublicService.returnResponseVO(ExceptionCodes.SUCCESS, null);
        }
        LOGGER.info("inner patient base SUCCESS ; patientId {}", patientId);
        Patient patient = this.patientService.getPatient(patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patient);
    }

    @RequestMapping("/list-patient-id")
    public ResponseVO<List<Patient>> queryPatientByIds(@RequestBody Set<Long> ucPatientIds) {
        List<Patient> patientList = patientMybatisService.queryPatientByIds(ucPatientIds);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientList);
    }

    /**
     * 获取患者用户认证状态
     *
     * @param patientId
     *
     * @return
     *
     * @throws PatientBusinessException
     */
    @RequestMapping("status")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<Integer> getPatientStatus(Long patientId) throws PatientBusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, 1);
    }

    /**
     * 医生针对患者求药暂停用药通知
     * @param requireReplyTemplateMsgBO
     * @return
     */
    @PostMapping("/require/notice")
    public ResponseVO<Void> requireProcessNotice(@RequestBody RequireReplyTemplateMsgBO requireReplyTemplateMsgBO) {
        LOGGER.info("医生针对患者求药暂停用药模板消息通知，参数信息 {}", requireReplyTemplateMsgBO.toString());
        patientService.requireProcessNotice(requireReplyTemplateMsgBO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 进入健康管家页面,有问题，未使用
     * @param patientId
     */
    @GetMapping(value = "/toHealthSteward")
    @ApiOperation(value = "toHealthSteward", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    @Deprecated 
    public void test(Long doctorId,Long patientId) {
        LOGGER.info("进入健康管家页面，参数信息 patientId：{}", patientId);
        patientService.toHealthSteward(doctorId,patientId);
    }
    
    /**
     * 注销患者
     * @param phone 患者手机号
     * @throws BusinessException 
     */
    @PostMapping("/deregister")
    public ResponseVO<Long> deregister(@RequestParam String phone) throws BusinessException {
        LOGGER.info("注销患者：phone={}", phone);
        return PublicService.returnResponseVO(patientService.deregister(phone));
    }


    /**
     * 用户中心注册 patient
     * @throws BusinessException
     */
    @PostMapping("/register-patient")
    public ResponseVO registerHandler(@RequestParam String ucUserId) throws BusinessException {
        LOGGER.info("用户中心患者注册：ucUserId：{}",  ucUserId);
        Long userId = UserUtil.getUcUserIdByEmUserId(ucUserId);
        patientService.wechatRegisterHandler(userId);
        return PublicService.returnResponseVO();
    }

    /**
     * 用户中心注册 patient
     * @throws BusinessException
     */
    @PostMapping("/register-patient-new")
    public ResponseVO registerHandler(@RequestBody @Valid PatientRegisterDTO patientRegisterDTO) throws BusinessException {
        LOGGER.info("用户中心患者注册/inner/patient/register-patient-new：emUserId={}, registerType={}",
                patientRegisterDTO.getEmUserId(), patientRegisterDTO.getRegisterType());
        Long ucUserId = UserUtil.getUcUserIdByEmUserId(patientRegisterDTO.getEmUserId());
        patientService.registerHandler(ucUserId, patientRegisterDTO.getRegisterType());
        return PublicService.returnResponseVO();
    }

    /**
     * 根据用户中心id查询头像url
     * @param patientId
     * @return
     */
    @GetMapping("headUrl")
    public ResponseVO<String> getPatientHeadUrl(Long patientId) {
        String patientVO = this.patientService.getPatientHeadUrlById(patientId);
        return PublicService.returnResponseVO(patientVO);
    }

    /**
     * 记录患者缓存
     * @param unionId
     * @param doctorId
     * @return
     */
    @GetMapping("/bind-cache")
    public void addCash(@RequestParam String unionId, @RequestParam Long doctorId, @RequestParam("source") Integer source){
        LOGGER.info("【用户中心调用】新患者绑定医生添加缓存：unionId：{}, doctorId:{}, source:{}",  unionId, doctorId, source);
        patientService.bindCache(unionId, doctorId, source);
        return;
    }


    @PostMapping("/record-bind-cache")
    public void recordCash(@RequestBody BindDoctorVO bindDoctorVO){
        LOGGER.info("【用户中心调用】新患者绑定医生添加缓存：unionId：{}, doctorId:{}, source:{}, remark:{}",  bindDoctorVO.getUnionId(), bindDoctorVO.getDoctorId(), bindDoctorVO.getBindSource(), bindDoctorVO.getRemarks());
        patientService.bindCache(bindDoctorVO.getUnionId(), bindDoctorVO);
        return;
    }

    @GetMapping("/record-effective-scan-cache")
    public void recordEffectiveScanCash(@RequestParam("unionId") String unionId) {
        LOGGER.info("【用户中心调用】新患者新扫码添加缓存：unionId：{}", unionId);
        patientService.recordEffectiveScanCash(unionId);
        return;
    }



    /**
     * 记录患者绑定来源缓存
     * @param ucUserId
     * @param doctorId
     * @return
     */
    @GetMapping("/bind-source-cache")
    public void addBindSourceCache(@RequestParam("ucUserId") Long ucUserId, @RequestParam("doctorId") Long doctorId, @RequestParam("source") Integer source){
        LOGGER.info("【用户中心调用】患者绑定医生添加来源缓存：ucUserId：{}, doctorId:{}, source:{}",  ucUserId, doctorId, source);
        patientService.addBindSourceCache(ucUserId, doctorId, source);
        return;
    }


    @PostMapping("/record-bind-source-cache")
    public void recordBindSourceCache(@RequestBody BindDoctorVO bindDoctorVO){
        LOGGER.info("【用户中心调用】患者绑定医生添加来源缓存：ucUserId：{}, doctorId:{}, source:{}, remark:{}",  bindDoctorVO.getUcUserId(), bindDoctorVO.getDoctorId(), bindDoctorVO.getBindSource(), bindDoctorVO.getBindSource(), bindDoctorVO.getBindSource());
        patientService.addBindSourceCache(bindDoctorVO.getUcUserId(), bindDoctorVO);
        return;
    }



    /**
     * 患者绑定医生
     * @param bindDoctorVO
     * @return
     */
    @PostMapping("/bind-doctor")
    public void bindDoctor(@RequestBody BindDoctorVO bindDoctorVO) throws BusinessException {
        LOGGER.info("三方合作 bind-doctor 患者绑定医生：bindDoctorVO：{}", bindDoctorVO);
        patientService.bindPatientDoctor(bindDoctorVO);
    }

    /**
     * 医生的患者换绑到其他医生
     * @param changeBindDoctor
     * @return
     */
    @PostMapping("/change-bind-doctor")
    public void changeBindDoctor(@RequestBody ChangeBindDoctorRequest changeBindDoctor) throws BusinessException {

        patientService.changeBindDoctor(changeBindDoctor);
    }

    /**
     * 批量拉黑患者的医生
     * @param changeBindDoctor
     * @return
     */
    @PostMapping("/delete-doctor-bind")
    public void deleteDoctorBind(@RequestBody ChangeBindDoctorRequest changeBindDoctor) throws BusinessException {

        patientService.deleteDoctorBind(changeBindDoctor);
    }

    /**
     * 批量拉黑患者的医生
     * @param changeBindDoctor
     * @return
     */
    @PostMapping("/recover-doctor-bind")
    public void recoverDoctorBind(@RequestBody ChangeBindDoctorRequest changeBindDoctor) throws BusinessException {

        patientService.recoverDoctorBind(changeBindDoctor);
    }


    /**
     * 患者绑定医生
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/bindDoctorByUcId")
    public String bindDoctorByUcId(@RequestParam Long ucPatientId, @RequestParam Long ucDoctorId) throws BusinessException {
        LOGGER.info("三方合作支付回调 患者绑定医生：ucPatientId：{}, doctorId:{}",  ucPatientId, ucDoctorId);
        return patientService.bindPatientDoctor(BindDoctorVO.builder().ucUserId(ucPatientId).ucDoctorId(ucDoctorId).isCallbackBind(Boolean.TRUE).build());
    }

    /**
     * 患者是否发起三方回话权限
     */
    @GetMapping("/checkImLimit")
    @ResponseBody
    @ApiOperation("患者是否发起三方回话权限 入参ucPatientId,返回true 可以发起回话 ")
    public ResponseVO<Boolean> checkImLimit(@RequestParam Long ucPatientId) throws InterruptedException {
        Boolean flag =patientService.checkImLimit(ucPatientId);
        return PublicService.returnResponseVO(flag);
    }

    /**
     * 获取患者是否存在绑定关系
     *
     * @param ucDoctorId 医生用户中心
     * @param phone      患者手机号
     * @throws BusinessException
     */
    @RequestMapping("/existPatientDoctorRelation")
    public ResponseVO<Boolean> existPatientDoctorRelation(@RequestParam("phone") String phone, @RequestParam("ucDoctorId") Long ucDoctorId) {
        // 参数校验
        if (phone == null || ucDoctorId == null) {
            LOGGER.error("Internal call parameter ERROR");
            PublicService.returnResponseVO(ExceptionCodes.FAILED, null);
        }
        LOGGER.info("Internal call parameter SUCCESS ; phone: {} , ucDoctorId:{}", phone, ucDoctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.patientService.existPatientDoctorRelation(phone, ucDoctorId));
    }

    /**
     * 通过手机号获取用户中心id
     *
     * @throws BusinessException
     */
    @RequestMapping("/getUserIdsByPhoneNum")
    public ResponseVO<Map<String, Long>> getUserIdsByPhoneNum(@RequestBody List<String> patientPhoneNums) {
        // 参数校验
        if (CollectionUtils.isEmpty(patientPhoneNums)) {
            LOGGER.error("Get ucUserId parameter ERROR");
            PublicService.returnResponseVO(ExceptionCodes.FAILED, null);
        }
        LOGGER.info("Get ucUserId parameter SUCCESS ; patientPhoneNums: {} ", patientPhoneNums);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.patientService.getUserIdsByPhoneNum(patientPhoneNums));
    }

    @PostMapping("/test/create/fillHealthInfoWorkOrder")
    public ResponseVO<Void> createFillHealthInfoWorkOrder(@RequestBody FillHealthInfoMqMsg fillHealthInfoMqMsg){
        LOGGER.info("测试接口创建患者建档工单: {} ", JSONObject.toJSON(fillHealthInfoMqMsg));
        patientService.testCreateFillHealthInfoWorkOrder(fillHealthInfoMqMsg);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 获取最近绑定的医生
     * @param ucPatientId
     * @return
     */
    @GetMapping("/doctor/latest")
    LatestPrescriptionDoctorDTO getLatestDoctor(@RequestParam("ucPatientId") Long ucPatientId){
        PatientPersonDoctor latestDoctor = patientPersonDoctorDao.getLatestDoctor(ucPatientId, PatientPersonDoctor.RELATION_FLAG_NORMALITY);
        if (Objects.isNull(latestDoctor)){
            return null;
        }
        return LatestPrescriptionDoctorDTO.builder().doctorId(latestDoctor.getPersonPK().getDoctorId()).ucDoctorId(latestDoctor.getUcDoctorId()).build();
    }

    /**
     * 获取最近绑定的医生
     * @param ucPatientId
     * @return
     */
    @GetMapping("/doctor/getLatestDoctorBySource")
    LatestPrescriptionDoctorDTO getLatestDoctorBySource(@RequestParam("ucPatientId") Long ucPatientId,@RequestParam("sourceList") List<Integer> sourceList){
        PatientPersonDoctor latestDoctor = patientPersonDoctorDao.getLatestDoctor(ucPatientId, PatientPersonDoctor.RELATION_FLAG_NORMALITY,sourceList);
        if (Objects.isNull(latestDoctor)){
            return null;
        }
        return LatestPrescriptionDoctorDTO.builder().doctorId(latestDoctor.getPersonPK().getDoctorId()).ucDoctorId(latestDoctor.getUcDoctorId()).build();
    }

    @GetMapping("/team/doctor/whetherConsult")
    public Boolean teamDoctorConsultCheck(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId){
        return patientDoctorService.teamDoctorConsultCheck(ucPatientId, ucDoctorId).getWhetherConsult();
    }

    @GetMapping("/team/doctor/teamDoctorConsultCount")
    public void teamDoctorConsultCount(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId){
        patientDoctorService.teamDoctorConsultCount(ucPatientId, ucDoctorId);
    }

    @GetMapping("/private/chat-group")
    public ResponseVO<CreateGroupVO> getPrivateChatGroupInfo(Long ucDoctorId) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, patientDoctorService.getPrivateChatGroupInfo(ucDoctorId));
    }

    @PostMapping("/pool/list")
    @ApiOperation(value = "患者池列表")
    public Result<PageResult<PatientPoolVO>> getPatientPoolList(@RequestBody @Valid PatientPoolParam patientPoolParam) {
        return Result.success(patientService.getPatientPoolList(patientPoolParam));
    }

    @PostMapping("/pool/info/list")
    @ApiOperation(value = "患者池明细列表")
    public Result<PageResult<PatientPoolVO>> getPatientPoolInfoList(@RequestBody @Valid PatientPoolParam patientPoolParam) {
        return Result.success(patientService.getPatientPoolInfoList(patientPoolParam));
    }

    @PostMapping("/bindDoctorWithSource")
    public Result<String> bindDoctorWithSource(@RequestBody BindDoctorRequest bindDoctorRequest) {
        LOGGER.info("inner带来源参数绑定医生和患者 BindDoctorRequest:{}", JSONUtil.toJsonStr(bindDoctorRequest));
        Result<String> data = Result.success();
        data.data(patientService.bindDoctorWithSource(bindDoctorRequest));
        return data;
    }
    @PostMapping("/menopause/doctor/page")
    @ApiOperation(value = "更年期项目推荐医生", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<RecommendDoctorResponse> getMenopauseDoctorList(@RequestBody QueryDoctorRequest param) {
        return Result.success(patientDoctorService.getMenopauseDoctorList(param));
    }

    @PostMapping("/canSendSupplementMedicalRecordWorkOrderOrNot")
    @ApiOperation(value = "查询是否可以推送补充诊疗记录工单", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<Map<String, Boolean>> canSendSupplementMedicalRecordWorkOrderOrNot(@RequestBody List<SendWorkOrderRequest> sendWorkOrderRequestList) {
        return Result.success(patientService.canSendSupplementMedicalRecordWorkOrderOrNot(sendWorkOrderRequestList));
    }

    /**
     * 只适用于除了问诊、补充诊疗记录、完善患者信息之外的后端业务入口取默认值  且 不是业务强相关
     *
     * @param dto
     * @return
     */
    @PostMapping("/getBusinessPatientProfileInfo")
    @ApiOperation(value = "后端查询业务关联就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<PatientProfileCommonVO> getBusinessPatientProfileInfo(@RequestBody PatientProfileBusinessDTO dto) {
        return Result.success(patientProfileService.getBusinessPatientProfileInfo(dto));
    }

    @PostMapping("/listPatientProfileInfo")
    @ApiOperation(value = "批量查询关联就诊人接口(不过滤删除禁用状态)", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<List<PatientProfileCommonVO>> listPatientProfileInfo(@RequestBody List<Long> patientProfileIds) {
        return Result.success(patientProfileService.listPatientProfileInfo(patientProfileIds));
    }

    @PostMapping("/listPatientProfileEffect")
    @ApiOperation(value = "根据ucPatientId查询有效就诊人列表", httpMethod = "POST")
    public Result<List<PatientProfileCommonVO>> listPatientProfileEffect(@RequestBody @Valid PatientProfileListDTO dto) {
        return Result.success(patientProfileService.patientProfileList(dto));
    }

    @PostMapping("/listPatientProfileCommon/batch")
    @ApiOperation(value = "批量查询就诊人列表公共方法", httpMethod = "POST")
    public Result<List<PatientProfileCommonVO>> listPatientProfileCommonBatch(@RequestBody @Valid PatientProfileListCommonDTO dto) {
        return Result.success(patientProfileService.listPatientProfileCommonBatch(dto));
    }

    @PostMapping("/listPatientProfileCommon/batch/responseVO")
    @ApiOperation(value = "批量查询就诊人列表公共方法", httpMethod = "POST")
    public ResponseVO<List<PatientProfileCommonVO>> listPatientProfileCommonBatchResponseVO(@RequestBody @Valid PatientProfileListCommonDTO dto) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, patientProfileService.listPatientProfileCommonBatch(dto));
    }

    @PostMapping("/listPatientProfileInfoByUcPatientIds")
    @ApiOperation(value = "批量查询关系为本人的就诊人信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<List<PatientProfileCommonVO>> listPatientProfileInfoByUcPatientIds(@RequestBody List<Long> ucPatientIds) {
        return Result.success(patientProfileService.listPatientProfileInfoByUcPatientIds(ucPatientIds));
    }

    @PostMapping("/searchPatientProfileIds")
    @ApiOperation(value = "搜索就诊人：不区分禁用状态", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<List<Long>> searchPatientProfileIds(@RequestBody PatientProfileSearchDTO dto) {
        return Result.success(patientProfileService.searchPatientProfileIds(dto));
    }

    @PostMapping("/initPatientProfile")
    @ApiOperation(value = "初始化本人就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<Void> initPatientProfile(@RequestBody PatientProfileSaveOrUpdateMqMsg msg) {
        patientProfileService.initPatientProfile(msg);
        return Result.success();
    }

    @PostMapping("/patientProfile/synSelf")
    @ApiOperation(value = "患者信息变更同步到本人就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<Void> synPatientToProfileSelf(@RequestBody PatientProfileCommonDTO dto) {
        patientProfileService.synPatientToProfileSelf(dto);
        return Result.success();
    }

    @PostMapping("/listPatientProfileInfoByUcPatientIds/responseVO")
    @ApiOperation(value = "批量查询关系为本人的就诊人信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<List<PatientProfileCommonVO>> listPatientProfileInfoByUcPatientIdsResponseVO(@RequestBody List<Long> ucPatientIds) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, patientProfileService.listPatientProfileInfoByUcPatientIds(ucPatientIds));
    }

    @PostMapping("/listPatientProfileInfo/responseVO")
    @ApiOperation(value = "批量查询关联就诊人接口(不过滤删除禁用状态)", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<List<PatientProfileCommonVO>> listPatientProfileInfoResponseVO(@RequestBody List<Long> patientProfileIds) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, patientProfileService.listPatientProfileInfo(patientProfileIds));
    }

    @PostMapping("/searchPatientProfileIds/responseVO")
    @ApiOperation(value = "搜索就诊人：不区分禁用状态", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<List<Long>> searchPatientProfileIdsResponseVO(@RequestBody PatientProfileSearchDTO dto) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, patientProfileService.searchPatientProfileIds(dto));
    }




    @PostMapping("/getBusinessPatientProfileInfo/responseVO")
    @ApiOperation(value = "后端查询业务关联就诊人", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<PatientProfileCommonVO> getBusinessPatientProfileInfoResponseVO(@RequestBody PatientProfileBusinessDTO dto) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, patientProfileService.getBusinessPatientProfileInfo(dto));
    }


    @PostMapping("/listPatientProfileEffect/responseVO")
    @ApiOperation(value = "根据ucPatientId查询有效就诊人列表", httpMethod = "POST")
    public ResponseVO<List<PatientProfileCommonVO>> listPatientProfileEffectResponseVO(@RequestBody @Valid PatientProfileListDTO dto) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, patientProfileService.patientProfileList(dto));
    }

    @GetMapping("/isAiCreateSendSupplementMedicalRecord")
    @ApiOperation(value = "ai判断是否可创建补充诊疗记录智能体", httpMethod = "POST")
    public Result<Boolean> isAiCreateSendSupplementMedicalRecord(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        return Result.success(patientService.canSendSupplementMedicalRecordWorkOrderOrNot(ucDoctorId, ucPatientId));
    }


}
