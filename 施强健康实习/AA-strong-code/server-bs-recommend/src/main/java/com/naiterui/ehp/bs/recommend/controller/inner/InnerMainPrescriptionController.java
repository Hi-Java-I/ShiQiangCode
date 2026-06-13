package com.naiterui.ehp.bs.recommend.controller.inner;

import cn.strong.erp.query.model.StaffVo;
import com.drstrong.health.common.dto.prescription.PrescriptionRecomAuditDTO;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.*;
import com.drstrong.health.common.request.QueryHabitualMedicationReq;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IPatientMedicationScheduleService;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.service.prescription.*;
import com.naiterui.ehp.bs.recommend.vo.PrescriptionSimpleInfo;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * @author zhangzhenwu
 */
@RestController
@RequestMapping("/inner/main/prescription")
@Slf4j
public class InnerMainPrescriptionController {

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private IPrescriptionRecomAuditService prescriptionRecomAuditService;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private PrescriptionOperationLogService prescriptionOperationLogService;

    @Resource
    private IPrescriptionDraftService prescriptionDraftService;
    @Resource
    private IPatientMedicationScheduleService patientMedicationScheduleService;

    @Resource
    private IPrescriptionUnionUseDrugService prescriptionUnionUseDrugService;

    /**
     * 保存、修改协定方
     *
     * @param dto
     * @return
     */
    @PostMapping("/saveOrUpdate/protocolPrescription")
    @ApiOperation(value = "保存、修改协定方", httpMethod = "POST")
    public ResponseVO<String> saveOrUpdateProtocolPrescription(@RequestBody @Valid ProtocolPrescriptionDTO dto) {
        return PublicService.returnResponseVO(prescriptionService.saveOrUpdateProtocolPrescription(dto));
    }

    @PostMapping("/queryByInstance")
    @ApiOperation(value = "根据父处方编号获取处方实例", httpMethod = "POST")
    public ResponseVO<Map<Long, PrescriptionSimpleInstanceBO>> queryByInstance(@RequestBody List<Long> instanceIds) {
        return PublicService.returnResponseVO(prescriptionInstanceRelationService.queryByInstance(instanceIds));
    }

    /**
     * 协定方分页列表
     *
     * @param request
     * @return
     */
    @PostMapping("/queryPage")
    @ApiOperation(value = "协定方分页列表", httpMethod = "POST")
    public PageResult<PrescriptionVO> queryPage(@RequestBody QueryPrescriptionRequest request) {
        return prescriptionService.queryPage(request);
    }

    @GetMapping("/query/prescriptionDetail")
    @ApiOperation(value = "协定方详情", httpMethod = "GET")
    public ResponseVO<PrescriptionVO> queryPrescriptionDetailInfo(@RequestParam("prescriptionSn") String prescriptionSn, @RequestParam("querySnapshotFlag") Boolean querySnapshotFlag) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescriptionService.queryPrescriptionDetailInfo(prescriptionSn, querySnapshotFlag));
    }


    @PostMapping("/delByPrescriptionSn")
    @ApiOperation(value = "删除处方", httpMethod = "POST")
    public ResponseVO<Void> delByPrescriptionSn(@RequestBody ProtocolPrescriptionDTO dto) {
        prescriptionService.delByPrescriptionSn(dto);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 修改处方使用状态(目前只有协定方，chinese_prescription_info)
     *
     * @param dto
     * @return
     */
    @PostMapping("/updateUseState")
    @ApiOperation(value = "修改协定方使用状态", httpMethod = "POST")
    public ResponseVO<Void> updateUseStateByPrescriptionSn(@RequestBody ProtocolPrescriptionDTO dto) {
        prescriptionService.updateUseStateByPrescriptionSn(dto);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @GetMapping("/check/automaticGenerateCombination")
    @ApiOperation(value = "校验是否自动生成推荐方", httpMethod = "GET")
    public Result<Boolean> checkAutomaticGenerateCombination(@RequestParam("prescriptionSn") String prescriptionSn, @RequestParam("operatorUcId") Long operatorUcId, @RequestParam("operatorName") String operatorName) {
        return Result.success(prescriptionService.checkAutomaticGenerateCombination(prescriptionSn, operatorUcId, operatorName));
    }


    /**
     * 修改处方使用状态 校验
     *
     * @param dto
     * @return
     */
    @PostMapping("/updateUseState/check")
    @ApiOperation(value = "修改协定方使用状态", httpMethod = "POST")
    public ResponseVO<ProtocolPrescriptionCheckVO> checkBeforeUpdateUseStateByPrescriptionSn(@RequestBody ProtocolPrescriptionDTO dto) {
        log.info("begin /updateUseState/check ProtocolPrescriptionDTO={}", dto);
        ProtocolPrescriptionCheckVO vo = prescriptionService.checkBeforeUpdateUseStateByPrescriptionSn(dto);
        log.info("end /updateUseState/check vo={}", vo);
        return PublicService.returnResponseVO(vo);
    }

    @PostMapping("/getByInstantIds")
    @ApiOperation(value = "获取处方状态", httpMethod = "POST")
    public Result<Map<Long, PrescriptionSimpleInstanceBO>> getByInstantIds(@RequestBody List<Long> instanceIdList) {
        return Result.success(prescriptionInstanceRelationService.querySimpleByInstanceId(instanceIdList));
    }

    @PostMapping("/queryConsultIdByInstanceSn")
    public Result<Map<String, Long>> queryConsultIdByInstanceId(@RequestBody List<String> instanceSnList) {
        return Result.success(prescriptionInstanceRelationService.queryConsultIdByInstanceSn(instanceSnList));
    }

    @PostMapping("/query-by-instantId")
    @ApiOperation(value = "获取处方状态（包含中西药处方、健康用品）", httpMethod = "POST")
    public Result<List<PrescriptionSimpleInstanceBO>> getByInstantIds(@RequestBody QuerySimpleByInstanceIdRequest querySimpleByInstanceIdRequest) {
        return Result.success(prescriptionInstanceRelationService.queryAllSimpleByInstanceId(querySimpleByInstanceIdRequest));
    }


    @PostMapping("/querySimpleByParentSn")
    @ApiOperation(value = "根据父处方编号获取处方实例", httpMethod = "POST")
    public Result<Map<String, List<PrescriptionSimpleInstanceBO>>> querySimpleByParentSn(@RequestBody List<String> parentSn) {
        return Result.success(prescriptionInstanceRelationService.querySimpleByParentSn(parentSn));
    }


    @PostMapping("/queryAllUnionPrescriptionByInstantIds")
    @ApiOperation(value = "根据处方实例id查询数据", httpMethod = "POST")
    public Result<Map<String, List<PrescriptionSimpleInstanceBO>>> queryAllUnionPrescriptionByInstantIds(@RequestBody List<Long> instantIds) {
        return Result.success(prescriptionInstanceRelationService.queryAllUnionPrescriptionByInstantIds(instantIds));
    }

    /**
     * 修改处方来源人ucId
     *
     * @param dto
     * @return
     */
    @PostMapping("/updateSourceUcIdByPrescriptionSn")
    @ApiOperation(value = "修改处方来源人ucId", httpMethod = "POST")
    public ResponseVO<Boolean> updateSourceUcIdByPrescriptionSn(@RequestBody ProtocolPrescriptionDTO dto) {
        prescriptionService.updateSourceUcIdByPrescriptionSn(dto);
        return PublicService.returnResponseVO(Boolean.TRUE);
    }

    @ApiOperation("关联推荐方")
    @GetMapping("/association")
    public ResponseEntity<Boolean> association(@NotNull(message = "协定方编码不能为空") String prescriptionSn, @NotNull(message = "关联协定方sn不能为空") String associationId) {
        prescriptionService.association(prescriptionSn, associationId);
        return ResponseEntity.ok(true);
    }

    @ApiOperation("【医生端、销售端】-协定方列表、对症药品")
    @PostMapping("/protocol-prescription/queryByPage")
    public Result<PageResult<PrescriptionSimpleVO>> queryByPage(@RequestBody QueryPrescriptionRequest request) throws BusinessException {
        return Result.success(prescriptionService.queryProtocolPrescriptionPage(request));
    }


    @ApiOperation("保存、修改协定方联合用药")
    @PostMapping("/saveOrUpdate/protocolPrescription/unionUseDrug")
    public ResponseVO<UnionDrugOperationResultVO> saveOrUpdateUnionUseDrug(@RequestBody UnionUseDrugReq req) throws BusinessException {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescriptionService.saveOrUpdateUnionUseDrug(req));
    }

    @ApiOperation("协定方联合用药详情")
    @GetMapping("/protocolPrescription/unionUseDrugDetail")
    public Result<List<PrescriptionUnionDrugVO>> getUnionUseDrugDetail(@RequestParam("prescriptionSn") String prescriptionSn) throws BusinessException {
        return Result.success(prescriptionService.getUnionUseDrugDetail(prescriptionSn));
    }

    @ApiOperation("协定方联合用药详情V2")
    @GetMapping("/protocolPrescription/unionUseDrugDetail/v2")
    public Result<List<PrescriptionUnionDrugVO>> getUnionUseDrugDetailV2(@RequestParam("unionUseDrugId") Long unionUseDrugId) throws BusinessException {
        return Result.success(prescriptionService.getUnionUseDrugDetailV2(unionUseDrugId));
    }

    @ApiOperation("批量删除联合用药")
    @PostMapping("/protocolPrescription/batchDelUnionUseDrug")
    public ResponseVO<Void> batchDelUnionUseDrug(@RequestBody List<String> prescriptionSns) throws BusinessException {
        prescriptionService.batchDelUnionUseDrug(prescriptionSns);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 人工审核推荐处方
     *
     * @param dto
     * @return
     */
    @PostMapping("/artificial/audit")
    @ApiOperation(value = "【CMS】-人工审核推荐处方", httpMethod = "POST")
    public ResponseVO<Void> artificialAudit(@RequestBody @Valid PrescriptionRecomAuditDTO dto) throws BusinessException {
        prescriptionRecomAuditService.artificialAudit(dto);
        return PublicService.returnResponseVO();
    }

    /**
     * 批量修改协定方使用状态
     *
     * @param request
     * @return
     */
    @PostMapping("/batch/updateUseState")
    @ApiOperation(value = "批量修改协定方使用状态", httpMethod = "POST")
    public Result<BatchOperationPrescriptionResponse> batchUpdateUseState(@RequestBody BatchOperationPrescriptionRequest request) throws BusinessException {
        return Result.success(prescriptionService.batchUpdateUseState(request));
    }


    /**
     * 批量获取推荐方总金额
     *
     * @param preIds
     * @return
     */
    @PostMapping("/batch/getPrescriptionPriceByPreIds")
    @ApiOperation(value = "批量获取推荐方总金额", httpMethod = "POST")
    public Result<Map<Long, BigDecimal>> getPrescriptionPriceByPreIds(@RequestBody List<Long> preIds) throws BusinessException {
        return Result.success(prescriptionRecommendService.getPrescriptionPriceByPreIds(preIds));
    }


    /**
     * 查询推荐处方详情
     *
     * @param prescriptionRecomId
     * @return
     */
    @GetMapping("/recom/getPrescriptionRecomById")
    @ApiOperation(value = "查询推荐处方详情", httpMethod = "GET")
    public Result<PrescriptionRecomVO> getPrescriptionRecomById(@RequestParam("prescriptionRecomId") Long prescriptionRecomId) throws BusinessException {
        return Result.success(prescriptionRecommendService.getPrescriptionRecomById(prescriptionRecomId));
    }

    @ApiOperation("操作分页查询")
    @PostMapping("/operationLogList")
    public PageResult<PrescriptionOperationLogVO> operationLogList(@RequestBody PrescriptionOperationLogRequest prescriptionOperationLogRequest) {
        return prescriptionOperationLogService.operationLogList(prescriptionOperationLogRequest);
    }

    @ApiOperation("操作记录详情")
    @GetMapping("/operationLog")
    public ResponseVO<PrescriptionVO> operationLog(@NotNull(message = "operationId不能为空") Long operationId) {
        return PublicService.returnResponseVO(prescriptionOperationLogService.operationLog(operationId));
    }

    @ApiOperation("医生换绑BD失效协定方审核工单/待办")
    @PostMapping("/bdModifyInvalidAgreementAudit")
    public ResponseVO<Void> bdModifyInvalidAgreementAudit(@RequestBody BdModifyInvalidAgreementAuditReq bdModifyInvalidAgreementAuditReq) {
        prescriptionDraftService.bdModifyInvalidAgreementAudit(bdModifyInvalidAgreementAuditReq);
        return PublicService.returnResponseVO();
    }

    @ApiOperation("获取BD的上级领导信息")
    @PostMapping("/getBdLeaderInfoList")
    public ResponseVO<List<StaffVo>> getBdLeaderInfoList(@RequestParam("erpId") String erpId) {
        return PublicService.returnResponseVO(prescriptionDraftService.getBdLeaderInfoList(erpId));
    }

    @ApiOperation("医生绑定BD生成协定方审核工单/待办")
    @GetMapping("/bdBindCreateAgreementAudit")
    public ResponseVO<Void> bdBindCreateAgreementAudit(@RequestParam("doctorId") Long doctorId, @RequestParam("erpId") String erpId) {
        prescriptionDraftService.bdBindCreateAgreementAudit(doctorId, erpId);
        return PublicService.returnResponseVO();
    }

    /**
     * 根据用药计划id查询卡片列表
     */
    @GetMapping("/queryMedicationEndTimeByMedicationScheduleId")
    @ApiOperation(value = "根据用药计划id查询卡片列表", httpMethod = "GET")
    public Result<Date> queryMedicationEndTimeByMedicationScheduleId(@RequestParam("medicationScheduleId") Long medicationScheduleId){
        return Result.success(patientMedicationScheduleService.queryMedicationEndTimeByMedicationScheduleId(medicationScheduleId));
    }

    /**
     * 医生端-协定方分页查询
     *
     * @param request
     * @return
     */
    @ApiOperation("医生端-协定方分页查询")
    @PostMapping("/aggPageQuery")
    public ResponseVO<PageResult<QueryPagePrescriptionVO>> aggPageQuery(@RequestBody QueryPrescriptionReq request){
        return PublicService.returnResponseVO(prescriptionService.pageQueryV2(request));
    }

    /**
     * 各端端-查询协定方
     *
     * @param request
     * @return
     */
    @ApiOperation("各端-协定方分页查询")
    @PostMapping("/simpleAggPageQuery")
    public ResponseVO<PageResult<QueryPagePrescriptionVO>> simpleAggPageQuery(@RequestBody QueryPrescriptionReq request){
        return PublicService.returnResponseVO(prescriptionService.simpleAggPageQuery(request));
    }

    @ApiOperation(value = "习惯用药协定方查询", httpMethod = "POST")
    @PostMapping("/habitualMedication/agreementQuery")
    public ResponseVO<ProtocolPrescriptionVO> queryAgreementForHabitualMedication(@RequestBody QueryHabitualMedicationReq queryHabitualMedicationReq) {
        return new ResponseVO<>(0, prescriptionService.queryAgreementForHabitualMedication(queryHabitualMedicationReq));
    }

    @ApiOperation(value = "根据协定方编号判断协定方是否存在", httpMethod = "GET")
    @GetMapping("/isExistBySn")
    public ResponseVO<Boolean> isExistBySn(@RequestParam("prescriptionSn") String prescriptionSn) {
        return PublicService.returnResponseVO(prescriptionService.isExistBySn(prescriptionSn));
    }

    @ApiOperation(value = "修复历史数据（协定方联合用药）", httpMethod = "POST")
    @PostMapping("/repairUnionUseDrugForPrescription")
    public Result<Integer> repairUnionUseDrugForPrescription(@RequestBody RepairUnionUseDrugReq req) {
        return Result.success(prescriptionUnionUseDrugService.repairUnionUseDrugForPrescription(req));
    }

    @ApiOperation("协定方联合用药列表")
    @GetMapping("/protocolPrescription/unionUseDrugList")
    Result<PrescriptionUnionUseDrugVO> unionUseDrugList(@RequestParam("prescriptionSn") String prescriptionSn) {
        return Result.success(prescriptionUnionUseDrugService.unionUseDrugList(prescriptionSn));
    }

    @ApiOperation("删除联合用药列表")
    @PostMapping("/delete/unionUseDrug")
    public Result<Void> deleteUnionUseDrug(@RequestBody DeleteUnionUseDrugReq req) {
        prescriptionUnionUseDrugService.deleteUnionUseDrug(req);
        return Result.success();
    }

    @ApiOperation("协定方联合用药Map")
    @PostMapping("/protocolPrescription/unionUseDrugMap")
    Result<Map<String, List<UnionUseDrugVO>>> unionUseDrugMap(@RequestBody List<String> prescriptionSns) {
        return Result.success(prescriptionUnionUseDrugService.unionUseDrugMap(prescriptionSns));
    }

    @ApiOperation("医患最近一个处方详情")
    @GetMapping("/recentOnePrescriptionInfo")
    public Result<PrescriptionSimpleInfo> recentOnePrescriptionInfo(@RequestParam("doctorUcId") Long doctorUcId, @RequestParam("patientUcId") Long patientUcId) throws BusinessException {
        return Result.success(prescriptionService.getRecentOnePrescriptionInfo(doctorUcId, patientUcId));
    }
}
