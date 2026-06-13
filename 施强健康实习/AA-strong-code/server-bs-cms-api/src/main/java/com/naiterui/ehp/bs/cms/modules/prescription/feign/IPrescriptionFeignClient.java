package com.naiterui.ehp.bs.cms.modules.prescription.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.prescription.PrescriptionRecomAuditDTO;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.*;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.vo.prescription.*;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 处方相关接口(非处方实例)
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2023/12/15
 */
@FeignClient(name = ServiceNameConstants.RECOMMEND, configuration = BusinessFeignClientsConfiguration.class)
public interface IPrescriptionFeignClient {

    /**
     * 保存修改协定方
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/main/prescription/saveOrUpdate/protocolPrescription")
    String saveOrUpdateProtocolPrescription(@RequestBody ProtocolPrescriptionDTO dto);

    /**
     * 协定方分页列表
     *
     * @param request
     * @return
     */
    @PostMapping("/inner/main/prescription/queryPage")
    PageResult<PrescriptionVO> queryPage(@RequestBody QueryPrescriptionRequest request);

    /**
     * 处方详情
     *
     * @param prescriptionSn
     * @return
     */
    @GetMapping("/inner/main/prescription/query/prescriptionDetail")
    PrescriptionVO queryPrescriptionDetailInfo(@RequestParam("prescriptionSn") String prescriptionSn, @RequestParam("querySnapshotFlag") Boolean querySnapshotFlag);


    /**
     * 删除处方
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/main/prescription/delByPrescriptionSn")
    void delByPrescriptionSn(@RequestBody ProtocolPrescriptionDTO dto);


    /**
     * 使用状态修改
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/main/prescription/updateUseState")
    void updateUseStateByPrescriptionSn(@RequestBody ProtocolPrescriptionDTO dto);

    /**
     * 使用状态修改
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/main/prescription/updateUseState/check")
    ProtocolPrescriptionCheckVO checkBeforeUpdateUseStateByPrescriptionSn(ProtocolPrescriptionDTO dto);


    /**
     * 修改处方来源人ucId
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/main/prescription/updateSourceUcIdByPrescriptionSn")
    Boolean updateSourceUcIdByPrescriptionSn(@RequestBody ProtocolPrescriptionDTO dto);

    /**
     * 关联推荐方
     */
    @GetMapping("/inner/main/prescription/association")
    void association(@RequestParam("prescriptionSn") String prescriptionSn, @RequestParam("associationId") String associationId);


    /**
     * 保存、修改协定方联合用药
     *
     * @param req
     * @return
     */
    @PostMapping("/inner/main/prescription/saveOrUpdate/protocolPrescription/unionUseDrug")
    UnionDrugOperationResultVO saveOrUpdateUnionUseDrug(@RequestBody UnionUseDrugReq req);

    /**
     * 协定方联合用药详情
     *
     * @param prescriptionSn
     * @return
     */
    @GetMapping("/inner/main/prescription/protocolPrescription/unionUseDrugDetail")
    Result<List<PrescriptionUnionDrugVO>> unionUseDrugDetail(@RequestParam("prescriptionSn") String prescriptionSn);

    /**
     * 协定方联合用药详情
     *
     * @param unionUseDrugId
     * @return
     */
    @GetMapping("/inner/main/prescription/protocolPrescription/unionUseDrugDetail/v2")
    Result<List<PrescriptionUnionDrugVO>> unionUseDrugDetailV2(@RequestParam("unionUseDrugId") Long unionUseDrugId);


    /**
     * 批量删除联合用药
     *
     * @param prescriptionSns
     * @return
     */
    @PostMapping("/inner/main/prescription/protocolPrescription/batchDelUnionUseDrug")
    void batchDelUnionUseDrug(@RequestBody List<String> prescriptionSns);

    /**
     * 审核推荐处方
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/main/prescription/artificial/audit")
    void artificialAudit(@RequestBody PrescriptionRecomAuditDTO dto) throws BusinessException;

    /**
     * 使用状态修改
     *
     * @param request
     * @return
     */
    @PostMapping("/inner/main/prescription/batch/updateUseState")
    Result<BatchOperationPrescriptionResponse> batchUpdateUseState(@RequestBody BatchOperationPrescriptionRequest request) throws BusinessException;


    /**
     * 批量获取推荐方总金额
     *
     * @param preIds
     * @return
     */
    @PostMapping("/inner/main/prescription/batch/getPrescriptionPriceByPreIds")
    Result<Map<Long, BigDecimal>> getPrescriptionPriceByPreIds(@RequestBody List<Long> preIds) throws BusinessException;

    @GetMapping("/inner/activityDisease/pageList")
    com.drstrong.health.common.model.PageResult<ActivityDiseaseVO> getActivityDiseasePage(@RequestParam(value = "patientUcId", required = true) Long patientUcId,
                                                                                          @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
                                                                                          @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize);

    @PostMapping("/inner/main/prescription/operationLogList")
    PageResult<PrescriptionOperationLogVO> operationLogList(@RequestBody PrescriptionOperationLogRequest prescriptionOperationLogRequest);

    @GetMapping("/inner/main/prescription/operationLog")
    PrescriptionVO operationLog(@RequestParam("operationId") Long operationId);

    @ApiOperation("医生换绑BD失效协定方审核工单/待办")
    @PostMapping("/inner/main/prescription/bdModifyInvalidAgreementAudit")
    void bdModifyInvalidAgreementAudit(@RequestBody BdModifyInvalidAgreementAuditReq bdModifyInvalidAgreementAuditReq);

    @ApiOperation("医生绑定BD生成协定方审核工单/待办")
    @GetMapping("/inner/main/prescription/bdBindCreateAgreementAudit")
    void bdBindCreateAgreementAudit(@RequestParam("doctorId") Long doctorId, @RequestParam("erpId") String erpId);

    @ApiOperation("修复历史数据（协定方联合用药）")
    @PostMapping("/inner/main/prescription/repairUnionUseDrugForPrescription")
    Result<Integer> repairUnionUseDrugForPrescription(@RequestBody RepairUnionUseDrugReq req);

    @ApiOperation("协定方联合用药列表")
    @GetMapping("/inner/main/prescription/protocolPrescription/unionUseDrugList")
    Result<PrescriptionUnionUseDrugVO> unionUseDrugList(@RequestParam("prescriptionSn") String prescriptionSn);

    @ApiOperation("删除联合用药列表")
    @PostMapping("/inner/main/prescription/delete/unionUseDrug")
    void deleteUnionUseDrug(@RequestBody DeleteUnionUseDrugReq req);

    @ApiOperation("批量查询协定方联合用药列表")
    @PostMapping("/inner/main/prescription/protocolPrescription/unionUseDrugMap")
    Result<Map<String, List<UnionUseDrugVO>>> unionUseDrugMap(@RequestBody List<String> prescriptionSns);

    @ApiOperation("校验是否可以正常自动生成推荐方")
    @GetMapping("/inner/main/prescription/check/automaticGenerateCombination")
    Result<Boolean> checkAutomaticGenerateCombination(@RequestParam("prescriptionSn") String prescriptionSn, @RequestParam("operatorUcId") Long operatorUcId, @RequestParam("operatorName") String operatorName);
}
