package com.naiterui.ehp.bs.emr.controller.offlinecase;

import cn.hutool.core.util.StrUtil;
import com.alibaba.nacos.common.utils.Objects;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.emr.dto.request.HisMedicalRecordDetailRequest;
import com.naiterui.ehp.bs.emr.service.offlinecase.IPatientDiseasePreService;
import com.naiterui.ehp.bs.emr.service.offlinecase.IPatientDiseaseService;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HealthArchivesParam;
import com.naiterui.ehp.bs.emr.vo.offlinecase.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @author zws
 * 线下病历
 */
@Slf4j
@Api(tags = "线下病历相关接口")
@RestController
@RequestMapping("/offline/case")
public class OfflineCaseController {

    @Autowired
    private IPatientDiseaseService patientDiseaseService;

    @Autowired
    private IPatientDiseasePreService patientDiseasePreService;

    @Value(value = "${offline.case.exception.message:卡片已失效，请点击聊天页下方“+”进去上传病历}")
    private String detailPreExceptionMessage;

    @ApiOperation(value = "获取线下病历初始化信息")
    @GetMapping("/init")
    public Result<OfflineMedicalRecordVO> initOfflineCase(HealthArchivesParam param) throws BusinessException {
        log.info("获取线下病历初始化信息 请求参数 param={}", param);
        return Result.success(patientDiseaseService.getOfflineCaseInitInfo(param));
    }

    @ApiOperation(value = "最近一次补充诊疗记录或开方诊断信息")
    @GetMapping("/recentDiagnosisInfo")
    public Result<List<DiagnosisVO>> recentDiagnosisInfo(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId) {
        log.info("最近一次补充诊疗记录或开方诊断信息查询接口 recentDiagnosisInfo 请求参数：role={}, userId={}, ucDoctorId={}, patientId={}", UserUtil.getRole(), UserUtil.getUserId(), doctorId, patientId);
        return Result.success(patientDiseaseService.recentDiagnosisInfo(doctorId, patientId));
    }
    @ApiOperation(value = "最近一次补充诊疗记录或开方诊断信息uc医患")
    @GetMapping("/recentDiagnosisInfoUc")
    public ResponseVO<List<DiagnosisVO>> recentDiagnosisInfoUc(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        //log.info("最近一次补充诊疗记录或开方诊断信息查询接口 recentDiagnosisInfo 请求参数：role={}, userId={}, ucDoctorId={}, ucpatientId={}", UserUtil.getRole(), UserUtil.getUserId(), ucDoctorId, ucPatientId);
        List<DiagnosisVO> diagnosisVOList = patientDiseaseService.recentDiagnosisInfoUc(ucDoctorId, ucPatientId);
        return PublicService.returnResponseVO(diagnosisVOList);
    }
    @ApiOperation(value = "补充诊疗记录")
    @PostMapping("/supplementMedicalRecord")
    public Result<SupplementMedicalRecordVO> supplementMedicalRecord(@RequestBody SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        log.info("补充诊疗记录 supplementMedicalRecord 请求参数：role={}, userId={}, param={}, prescriptionInfo={}", UserUtil.getRole(), UserUtil.getUserId(), supplementMedicalRecordDTO, supplementMedicalRecordDTO.getPrescriptionInfo());
        SupplementMedicalRecordVO supplementMedicalRecordVO = patientDiseaseService.supplementMedicalRecord(supplementMedicalRecordDTO);
        // 补充诊疗记录,在事务提交完成后执行一些操作
        patientDiseaseService.supplementMedicalRecordPostProcessor(supplementMedicalRecordVO);
        return Result.success(supplementMedicalRecordVO);
    }

    @ApiOperation(value = "修改补充诊疗记录")
    @PostMapping("/supplementMedicalRecord/update")
    public Result<SupplementMedicalRecordVO> supplementMedicalRecordUpdate(@RequestBody SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        log.info("补充诊疗记录 supplementMedicalRecordUpdate 请求参数：role={}, userId={}, param={}", UserUtil.getRole(), UserUtil.getUserId(), supplementMedicalRecordDTO);
        return Result.success(patientDiseaseService.supplementMedicalRecordUpdate(supplementMedicalRecordDTO));
    }

    @ApiOperation(value = "修改补充诊疗记录V2")
    @PostMapping("/supplementMedicalRecord/v2/update")
    public Result<SupplementMedicalRecordVO> supplementMedicalRecordV2Update(@RequestBody SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        log.info("补充诊疗记录 supplementMedicalRecordV2Update 请求参数：role={}, userId={}, param={}", UserUtil.getRole(), UserUtil.getUserId(), supplementMedicalRecordDTO);
        return patientDiseaseService.supplementMedicalRecordV2Update(supplementMedicalRecordDTO);
    }

    @ApiOperation(value = "补充诊疗记录删除")
    @PostMapping("/supplementMedicalRecord/v2/remove")
    public Result<Void> supplementMedicalRecordV2Remove(@RequestBody @Valid SupplementMedicalRecordCommonDTO request) {
        log.info("补充诊疗记录 supplementMedicalRecordV2Remove 请求参数：role={}, userId={}, request={}", UserUtil.getRole(), UserUtil.getUserId(), request);
        return patientDiseaseService.supplementMedicalRecordV2Remove(request);
    }

    @ApiOperation(value = "补充诊疗记录操作按钮")
    @PostMapping("/supplementMedicalRecord/v2/operation")
    public Result<SupplementMedicalRecordOperationVO> supplementMedicalRecordOperation(@RequestBody @Valid SupplementMedicalRecordCommonDTO request) {
        log.info("补充诊疗记录 supplementMedicalRecordOperation 请求参数：role={}, userId={}, request={}", UserUtil.getRole(), UserUtil.getUserId(), request);
        SupplementMedicalRecordOperationVO vo = patientDiseaseService.supplementMedicalRecordOperation(request);
        return Result.success(vo);
    }

    @ApiOperation(value = "最近一次补充诊疗记录权限设置查询接口")
    @GetMapping("/recentSupplementMedicalRecordPermission")
    public Result<SupplementMedicalRecordPermissionVO> recentSupplementMedicalRecordPermission(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        log.info("最近一次补充诊疗记录权限设置查询接口 recentSupplementMedicalRecordPermission 请求参数：role={}, userId={}, ucDoctorId={}, ucPatientId={}", UserUtil.getRole(), UserUtil.getUserId(), ucDoctorId, ucPatientId);
        return Result.success(patientDiseaseService.recentSupplementMedicalRecordPermission(ucDoctorId, ucPatientId));
    }

    @Deprecated
    @ApiOperation(value = "添加线下病历")
    @PostMapping("/save")
    public Result<OfflineMedicalRecordGroupVO> saveOfflineCase(@RequestBody OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO) throws BusinessException {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        log.info("添加线下病历 请求参数：role={}, userId={}, param={}", role, userId, offlineMedicalRecordDetailVO);
        return Result.success(patientDiseaseService.addOfflineCase(offlineMedicalRecordDetailVO));
    }

    @Deprecated
    @ApiOperation(value = "更新线下病历")
    @PostMapping("/update")
    public Result<OfflineMedicalRecordGroupVO> updateOfflineCase(@RequestBody OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO) throws BusinessException {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        log.info("更新线下病历 请求参数：id=:{}, role={}, userId={},param={}", offlineMedicalRecordDetailVO.getId(), role, userId, offlineMedicalRecordDetailVO);
        AssertUtils.notNull(offlineMedicalRecordDetailVO.getId(), "病历id不能为空");
        return Result.success(patientDiseaseService.updateOfflineCase(offlineMedicalRecordDetailVO));
    }

    @ApiOperation(value = "检查是否有权更新")
    @GetMapping("/update/check")
    public Result<Boolean> checkUpdateOfflineCase(@RequestParam String caseId) throws BusinessException {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        log.info("检查是否有权更新线下病历 请求参数：id=:{}, role={}, userId={}", caseId, role, userId);
        AssertUtils.notNull(caseId, "病历id不能为空");
        return Result.success(patientDiseaseService.checkUpdateOfflineCase(caseId));
    }

    @ApiOperation(value = "线下病历列表")
    @GetMapping("/list")
    public Result<PageResult<OfflineMedicalRecordVO>> getOfflineCaseList(HealthArchivesParam param) throws BusinessException {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        param.setRole(role).setUserId(userId);
        log.info("线下病历列表 请求参数：ucPatientId = {}, ucDoctorId = {}, role={}, userId={}", param.getUcPatientId(), param.getUcDoctorId(), role, userId);
        return Result.success(patientDiseaseService.getOfflineCaseList(param));
    }

    @ApiOperation(value = "金华病历详情")
    @PostMapping("/his/details")
    public Result<MedicalRecordDetailVO> getMedicalRecordDetail(@RequestBody HisMedicalRecordDetailRequest request) throws BusinessException {
        return Result.success(patientDiseaseService.getDetail(request));
    }

    @ApiOperation(value = "线下病历详情")
    @GetMapping("/detail")
    public Result<OfflineMedicalRecordDetailVO> getOfflineCaseDetail(String id, @RequestParam(value = "verificationIdentity", required = false, defaultValue = "1") Integer verificationIdentity) throws BusinessException {
        log.info("获取线下病历详情 请求参数：id = {} , verificationIdentity={}", id, verificationIdentity);
        AssertUtils.notNull(id, "病历id不能为空");
        return Result.success(patientDiseaseService.getOfflineCaseDetail(id, verificationIdentity));
    }

    @ApiOperation(value = "初诊患者添加预线下病历")
    @PostMapping("/savePre")
    public Result<String> savePreOfflineCase(@RequestBody PreOfflineMedicalRecordDetailVO request) throws BusinessException {
        log.info("初诊患者预添加线下病历 请求参数：param={}", request);
        return Result.success(patientDiseasePreService.addPreOfflineCase(request));
    }

    @ApiOperation(value = "患者更新预线下病历")
    @PostMapping("/updatePre")
    public Result<String> updatePreOfflineCase(@RequestBody PreOfflineMedicalRecordDetailVO request) throws BusinessException {
        log.info("患者更新预线下病历 请求参数：{}", request);
        AssertUtils.notNull(request.getId(), "病历id不能为空");
        return Result.success(patientDiseasePreService.updatePreOfflineCase(request));
    }

    @ApiOperation(value = "根据id查询未被整理过的预线下病历详情")
    @GetMapping("/detailPre")
    public Result<PreOfflineMedicalRecordDetailVO> getPreOfflineCaseDetail(@RequestParam("id") String id) throws BusinessException {
        log.info("获取预线下病历详情 请求参数：id = {}", id);
        if (Objects.equals(id, "null")) {
            id = null;
        }
        AssertUtils.notNull(id, detailPreExceptionMessage);
        return Result.success(patientDiseasePreService.getPreOfflineCaseDetail(id));
    }

    @ApiOperation(value = "根据id或者用户中心id查询是否存在需要回显的预线下病历详情")
    @GetMapping("/detailPreByIdOrUcId")
    public Result<PreOfflineMedicalRecordDetailVO> getPreOfflineCaseDetailByIdOrUcId(String id, Long ucDoctorId, Long ucPatientId) throws BusinessException {
        log.info("根据id或者用户中心id查询是否存在需要回显的预线下病历详情 请求参数：id = {}，ucDoctorId = {}，ucPatientId = {}", id, ucDoctorId, ucPatientId);
        return Result.success(patientDiseasePreService.getPreOfflineCaseDetailByIdOrUcId(id, ucDoctorId, ucPatientId));
    }

    @ApiOperation(value = "根据医患id查询预线下病历详情")
    @GetMapping("/detailPreByUcUserId")
    public Result<PreOfflineMedicalRecordDetailVO> getPreOfflineCaseDetailByUcUserId(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) throws BusinessException {
        log.info("根据医患用户中心id获取预线下病历详情 请求参数：ucDoctorId = {}，ucPatientId = {}", ucDoctorId, ucPatientId);
        AssertUtils.notNull(ucDoctorId, "医生用户中心id不能为空");
        AssertUtils.notNull(ucPatientId, "患者用户中心id不能为空");
        return Result.success(patientDiseasePreService.getPreOfflineCaseDetailByUcUserId(ucDoctorId, ucPatientId));
    }

    @ApiOperation(value = "根据入参情况查询预线下病历详情")
    @GetMapping("/detailPreByParam")
    public Result<PreOfflineMedicalRecordDetailVO> getPreOfflineCaseDetailByParam(String id, Long ucDoctorId, Long ucPatientId) throws BusinessException {
        log.info("根据入参情况查询预线下病历详情 请求参数：id = {}，ucDoctorId = {}，ucPatientId = {}", id, ucDoctorId, ucPatientId);
        return Result.success(patientDiseasePreService.getPreOfflineCaseDetailByParam(id, ucDoctorId, ucPatientId));
    }

    @ApiOperation(value = "根据医患用户中心id获取预线下病历是否存在")
    @GetMapping("/simpleDetailPre")
    public Result<Integer> getSimplePreOfflineCaseDetail(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) throws BusinessException {
        log.info("根据医患用户中心id获取预线下病历是否存在 请求参数：ucDoctorId = {}，ucPatientId = {}", ucDoctorId, ucPatientId);
        AssertUtils.notNull(ucDoctorId, "医生用户中心id不能为空");
        AssertUtils.notNull(ucPatientId, "患者用户中心id不能为空");
        return Result.success(patientDiseasePreService.getPreOfflineCaseDetailByUcUserId(ucDoctorId, ucPatientId).getPreOfflineIsExist());
    }

    @Deprecated
    @ApiOperation(value = "历史预线下病历数据处理")
    @PostMapping("/historyPreDataDeal")
    public Result<Void> historyPreDataDeal() {
        patientDiseasePreService.historyPreDataDeal();
        return Result.success();
    }

    @Deprecated
    @ApiOperation(value = "历史预线下病历问题数据处理")
    @PostMapping("/historyPreErrorDataDeal")
    public Result<Void> historyPreErrorDataDeal() {
        patientDiseasePreService.historyPreErrorDataDeal();
        return Result.success();
    }

}
