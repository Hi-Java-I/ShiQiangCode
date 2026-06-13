package com.naiterui.ehp.bs.emr.controller.healtharchives;


import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.PatientMedicalRecordVO;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.emr.enums.HealthArchivesOperateTypeVoEnum;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.service.IHealthArchivesService;
import com.naiterui.ehp.bs.emr.service.ILogService;
import com.naiterui.ehp.bs.emr.service.IPhrHealthInfoService;
import com.naiterui.ehp.bs.emr.vo.UnifiedMedicalRecordV2VO;
import com.naiterui.ehp.bs.emr.vo.UnifiedMedicalRecordVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @author: zkp
 */

@Slf4j
@Api(tags = "EMR 服务健康档案统一接口")
@RestController
@RequestMapping("/health-archives")
public class HealthArchivesController {

    @Autowired
    private IHealthArchivesService healthArchivesService;

    @Autowired
    private ILogService logService;

    @Autowired
    private IPhrHealthInfoService phrHealthInfoService;

    @ApiOperation(value = "发送病历前校验问诊状态")
    @GetMapping("/check-cure")
    public CommonResponse checkCureConsult(Long ucPatientId) throws BusinessException {
        AssertUtils.notNull(ucPatientId, "患者Id不能为空");
        log.info("发送病历前校验问诊状态 请求参数：ucPatientId = {}", ucPatientId);
        String existKey = RedisKeyGenerator.genConsultKey(UserUtil.getUserId(), ucPatientId);
        if (!RedisUtil.keyOps().existsKey(existKey)) {
            throw new BusinessException(ExceptionCodes.NEED_APPLY_SESSION);
        }
        return CommonResponse.success();
    }


    @ApiOperation(value = "线上病历详情")
    @GetMapping("/online/case/detail")
    public CommonResponse<OnlineCaseDetailVO> getOnlineCaseDetail(String id) throws BusinessException {
        AssertUtils.notNull(id, "病历id不能为空");
        log.info("获取线上病历详情 请求参数：id = {}", id);
        return healthArchivesService.getOnlineCaseDetail(id);
    }


    @ApiOperation(value = "线上病历列表")
    @RequestMapping("/online/case/list")
    public CommonResponse<PageResult<OnlineCaseVO>> getOnlineCaseList(HealthArchivesParam param) throws BusinessException {
        log.info("获取线上病历列表 请求参数 param={}", param);
        return healthArchivesService.getOnlineCaseList(param);
    }

    @ApiOperation(value = "诊疗记录电子病例列表")
    @RequestMapping("/patient/medicalRecord/list")
    public CommonResponse<PageResult<PatientMedicalRecordVO>> getPatientMedicalRecordList(@RequestParam(value = "doctorUcId", required = false) Long doctorUcId,
                                                                                          @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
                                                                                          @RequestParam(value = "patientProfileSearchKey", required = false)  String patientProfileSearchKey,
                                                                                          @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        log.info("获取患者诊疗记录电子病例，pageNo:{},pageSize:{}", pageNo, pageSize);
        return healthArchivesService.getPatientMedicalRecordList(doctorUcId, pageNo, pageSize, patientProfileSearchKey);
    }

    @ApiOperation(value = "患者删除自己的线上病历")
    @RequestMapping("/online/patient/delete")
    public CommonResponse<Void> patientDeleteMedicalRecord(String medicalRecordId) throws BusinessException {
        log.info("患者删除自己的线上病历 请求参数 medicalRecordId={}", medicalRecordId);
        return healthArchivesService.patientDeleteMedicalRecord(medicalRecordId);
    }

    @ApiOperation(value = "获取线下病历初始化信息")
    @GetMapping("/offline/case/init")
    public CommonResponse<OfflineCaseVO> initOfflineCase(HealthArchivesParam param) throws BusinessException {
        log.info("获取线下病历初始化信息 请求参数 param={}", param);
        return healthArchivesService.getOfflineCaseInitInfo(param);
    }

    @ApiModelProperty("推送病历")
    @GetMapping("/pushOfflineCase")
    Result<Void> pushOfflineCase(@RequestParam("patientDiseaseId") String patientDiseaseId,
                                 @RequestParam("ucUserId") Long ucUserId,
                                 @RequestParam("uploadType") Integer uploadType) {
        log.info("医助推送病历patientDiseaseId:{}, ucUserId:{}, uploadType:{}", patientDiseaseId, ucUserId, uploadType);
        return healthArchivesService.pushOfflineCase(patientDiseaseId, ucUserId, uploadType);
    }

    @ApiOperation(value = "检查是否有权更新")
    @GetMapping("/offline/case/update/check")
    public CommonResponse<Boolean> checkUpdateOfflineCase(@RequestParam String caseId) throws BusinessException {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        log.info("检查是否有权更新线下病历 请求参数：id=:{}, role={}, userId={}", caseId, role, userId);
        AssertUtils.notNull(caseId, "病历id不能为空");
        return healthArchivesService.checkUpdateOfflineCase(caseId);
    }

    @ApiOperation(value = "线下病历列表")
    @RequestMapping("/offline/case/list")
    public CommonResponse<PageResult<OfflineCaseVO>> getOfflineCaseList(HealthArchivesParam param) throws BusinessException {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        log.info("线下病历列表 请求参数：ucPatientId = {}, ucDoctorId = {}, role={}, userId={}", param.getUcPatientId(), param.getUcDoctorId(), role, userId);
        return healthArchivesService.getOfflineCaseList(param);
    }

    @ApiOperation(value = "线下病历详情")
    @GetMapping("/offline/case/detail")
    public CommonResponse<OfflineCaseDetailVO> getOfflineCaseDetail(String id) throws BusinessException {
        log.info("获取线下病历详情 请求参数：id = {}", id);
        AssertUtils.notNull(id, "病历id不能为空");
        return healthArchivesService.getOfflineCaseDetail(id);
    }

    @ApiOperation(value = "操作日志列表")
    @GetMapping("/log")
    public CommonResponse<PageResult<OperationLogVO>> getOperationLog(HealthArchivesParam param) throws BusinessException{
        log.info("获取操作日志 请求参数：param:{}", param);
        return logService.getOperationLog(param);
    }

    @ApiOperation(value = "操作日志-时间维度")
    @GetMapping("/log/time/query")
    public Result<PageResult<OperationLogDateVO>> getOperationLogTimeQuery(HealthArchivesParam param) throws BusinessException {
        log.info("获取操作日志-时间维度 请求参数：param:{}", param);
        return Result.success(logService.getOperationLogTimeQuery(param));
    }

    @ApiOperation(value = "操作日志-服务类型")
    @GetMapping("/log/type")
    public Result<List<HealthArchivesOperateTypeVoEnum>> getOperationLogType() {
        return Result.success(Arrays.asList(HealthArchivesOperateTypeVoEnum.values()));
    }

    @ApiOperation(value = "是否完善过健康信息")
    @GetMapping("/check-healthInfo")
    public Result<Integer> checkPatientHealthInfo(@RequestParam Long ucPatientId) {
        log.info("是否完善过健康信息 请求参数：ucPatientId:{}", ucPatientId);
        return Result.success(Objects.isNull(phrHealthInfoService.getPatientHealthInfo(ucPatientId)) ? YesNoEnum.NO.getValue() : YesNoEnum.YES.getValue());
    }


    @ApiOperation(value = "发送健康信息IM消息")
    @GetMapping("/send-healthInfo")
    public Result<Integer> sendHealthInfoMsg(@RequestParam String groupId, @RequestParam Long ucPatientId) {
        log.info("发送健康信息IM消息 请求参数：groupId:{}", groupId);
        phrHealthInfoService.sendPatientHealthInfo(ucPatientId, groupId);
        return Result.success();
    }


    @ApiOperation(value = "【BD工作台】病历分页列表(包含线上线下)")
    @RequestMapping("/unified/medicalRecord/list")
    public CommonResponse<PageResult<UnifiedMedicalRecordVO>> unifiedMedicalRecordList(HealthArchivesParam param){
        return CommonResponse.success(healthArchivesService.unifiedMedicalRecordList(param));
    }

    @ApiOperation(value = "【BD工作台】病历分页列表(包含线上线下)V2")
    @RequestMapping("/unified/medicalRecord/list/V2")
    public CommonResponse<PageResult<UnifiedMedicalRecordV2VO>> unifiedMedicalRecordListV2(HealthArchivesParam param){
        param.setRole(UserUtil.getRole());
        return CommonResponse.success(healthArchivesService.unifiedMedicalRecordListV2(param));
    }
}
