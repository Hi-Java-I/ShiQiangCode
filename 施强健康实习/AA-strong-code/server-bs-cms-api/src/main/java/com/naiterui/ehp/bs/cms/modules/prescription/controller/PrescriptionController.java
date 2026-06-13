package com.naiterui.ehp.bs.cms.modules.prescription.controller;


import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.*;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.request.product.QuerySkuDetailByNameReq;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.constants.OperationPrescriptionTypeEnum;
import com.naiterui.ehp.bs.cms.common.enums.OperateTypeEnum;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.prescription.feign.IPrescriptionFeignClient;
import com.naiterui.ehp.bs.cms.modules.prescription.feign.plus.PrescriptionFeignPlus;
import com.naiterui.ehp.bs.cms.modules.prescription.service.IPrescriptionService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionOperationLogService;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;


/**
 * @author zhangzhenwu
 */
@Slf4j
@Validated
@Api(tags = "处方")
@RestController
@RequestMapping("cms/prescription/")
public class PrescriptionController {

    @Resource
    private IPrescriptionFeignClient prescriptionFeignClient;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private IPrescriptionOperationLogService prescriptionOperationLogService;

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private PrescriptionFeignPlus prescriptionFeignPlus;


    /**
     * 保存、修改协定方
     *
     * @param dto
     * @return
     */
    @PostMapping("/saveOrUpdate/protocolPrescription")
    @ApiOperation(value = "保存、修改协定方", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:saveOrUpdate')")
    public CommonResponse<Void> saveOrUpdateProtocolPrescription(@RequestBody @Valid ProtocolPrescriptionDTO dto) throws BusinessException {
        prescriptionService.saveOrUpdateProtocolPrescription(dto);
        return CommonResponse.success();
    }


    /**
     * 协定方分页列表
     *
     * @param request
     * @return
     */
    @PostMapping("/queryPage")
    @ApiOperation(value = "协定方分页列表", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:list')")
    public CommonResponse<PageResult<PrescriptionVO>> queryPage(@RequestBody QueryPrescriptionRequest request) {
        return CommonResponse.success(prescriptionFeignClient.queryPage(request));
    }

    @GetMapping("/query/prescriptionDetail")
    @ApiOperation(value = "处方详情", httpMethod = "GET")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:detail')")
    public CommonResponse<PrescriptionVO> queryPrescriptionDetailInfo(@RequestParam("prescriptionSn") String prescriptionSn, @RequestParam("querySnapshotFlag") Boolean querySnapshotFlag) {
        return CommonResponse.success(prescriptionService.queryPrescriptionDetailInfo(prescriptionSn, querySnapshotFlag));
    }


    @PostMapping("/delByPrescriptionSn")
    @ApiOperation(value = "删除处方", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:del')")
    public CommonResponse<Void> delByPrescriptionSn(@RequestBody ProtocolPrescriptionDTO dto) {
        dto.setOperatorUcId(UserUtil.getUserId());
        dto.setOperatorUcName(UserUtils.getUser().getUsername());
        prescriptionOperationLogService.addOperationLog(dto.getPrescriptionSn(), OperationPrescriptionTypeEnum.PRESCRIPTION.getCode(), UserUtils.getUser().getUsername(), OperateTypeEnum.DELETE.getCode());
        prescriptionFeignClient.delByPrescriptionSn(dto);
        return CommonResponse.success();
    }

    @PostMapping("/delByPrescriptionSn/batch")
    @ApiOperation(value = "批量删除协定方", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:del')")
    public CommonResponse<Void> delByPrescriptionSnBatch(@RequestBody ProtocolPrescriptionDTO dto) {
        dto.setOperatorUcId(UserUtil.getUserId());
        String operatorUcName = UserUtils.getUser().getUsername();
        for (String prescriptionSn : dto.getPrescriptionSnList()) {
            prescriptionOperationLogService.addOperationLog(prescriptionSn, OperationPrescriptionTypeEnum.PRESCRIPTION.getCode(), operatorUcName, OperateTypeEnum.DELETE.getCode());
            ProtocolPrescriptionDTO request = new ProtocolPrescriptionDTO();
            request.setPrescriptionSn(prescriptionSn);
            request.setOperatorUcId(dto.getOperatorUcId());
            request.setOperatorUcName(operatorUcName);
            prescriptionFeignClient.delByPrescriptionSn(request);
        }
        return CommonResponse.success();
    }

    @PostMapping("/updateUseState")
    @ApiOperation(value = "修改协定方使用状态", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:updateUseState')")
    public CommonResponse<Boolean> updateUseStateByPrescriptionSn(@RequestBody ProtocolPrescriptionDTO dto) {
        dto.setOperatorUcId(UserUtil.getUserId());
        dto.setOperatorUcName(UserUtils.getUser().getUsername());
        prescriptionFeignClient.updateUseStateByPrescriptionSn(dto);
        Integer operateType = dto.getUseState() == 1 ? OperateTypeEnum.USE.getCode() : OperateTypeEnum.UN_USE.getCode();
        prescriptionOperationLogService.addOperationLog(dto.getPrescriptionSn(), OperationPrescriptionTypeEnum.PRESCRIPTION.getCode(), UserUtils.getUser().getUsername(), operateType);
        Boolean b = Boolean.TRUE;
        if (dto.getAutomaticGenerateFlag()) {
            // 需要自动生成（去校验）
            b = prescriptionFeignPlus.checkAutomaticGenerateCombination(dto.getPrescriptionSn(), dto.getOperatorUcId(), dto.getOperatorUcName());
        }
        return CommonResponse.success(b);
    }

    @PostMapping("/updateUseState/check")
    @ApiOperation(value = "修改协定方使用状态前的校验", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:updateUseState')")
    public CommonResponse<ProtocolPrescriptionCheckVO> checkBeforeUpdateUseStateByPrescriptionSn(@RequestBody ProtocolPrescriptionDTO dto) {
        log.info("/updateUseState/check ProtocolPrescriptionDTO={}", dto);
        dto.setOperatorUcId(UserUtil.getUserId());
        return CommonResponse.success(prescriptionFeignClient.checkBeforeUpdateUseStateByPrescriptionSn(dto));
    }


    @ApiOperation("协定方查询并导出")
    @PostMapping("/export")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:export')")
    public void protocolPrescriptionExport(@RequestBody QueryPrescriptionRequest request, HttpServletResponse response) throws IOException {
        prescriptionService.protocolPrescriptionExport(request, response);
    }

    @ApiOperation("关联协定方")
    @SysLog("关联协定方")
    @GetMapping("/association")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:association')")
    public CommonResponse<Boolean> association(@NotNull(message = "协定方编码不能为空") String prescriptionSn, @NotNull(message = "关联协定方sn不能为空") String associationId) {
        prescriptionFeignClient.association(prescriptionSn, associationId);
        return CommonResponse.success(true);
    }

    /**
     * 保存、修改联合用药（批量关联）
     *
     * @param req
     * @return
     */
    @PostMapping("/saveOrUpdate/unionUseDrug")
    @ApiOperation(value = "保存、修改联合用药（批量关联）", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:updateUnionUseDrug')")
    public CommonResponse<UnionDrugOperationResultVO> saveOrUpdateUnionUseDrug(@RequestBody @Valid UnionUseDrugReq req) throws BusinessException {
        return CommonResponse.success(prescriptionService.saveOrUpdateUnionUseDrug(req));
    }

    /**
     * 删除联合用药列表
     */
    @PostMapping("/delete/unionUseDrug")
    @ApiOperation(value = "删除联合用药列表", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:updateUnionUseDrug')")
    public CommonResponse<Void> deleteUnionUseDrug(@RequestBody @Valid DeleteUnionUseDrugReq req) throws BusinessException {
        prescriptionService.deleteUnionUseDrug(req);
        return CommonResponse.success();
    }

    /**
     * 联合用药详情
     *
     * @param
     * @return
     */
    @GetMapping("/unionUseDrug/detail")
    @ApiOperation(value = "联合用药详情", httpMethod = "GET")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:unionUseDrugDetail')")
    public CommonResponse<List<PrescriptionUnionDrugVO>> unionUseDrugDetail(@RequestParam("unionUseDrugId") Long unionUseDrugId) {
        return CommonResponse.success(prescriptionService.unionUseDrugDetail(unionUseDrugId));
    }

    /**
     * 联合用药列表
     */
    @PostMapping("/unionUseDrug/list")
    @ApiOperation(value = "联合用药列表", httpMethod = "GET")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:unionUseDrugDetail')")
    public CommonResponse<PrescriptionUnionUseDrugVO> unionUseDrugList(@RequestBody List<String> prescriptionSns) {
        if (CollectionUtil.isEmpty(prescriptionSns)) {
            return CommonResponse.fail(ResultStatus.PARAM_ERROR);
        }
        return CommonResponse.success(prescriptionService.unionUseDrugList(prescriptionSns.get(0)));
    }


    /**
     * 批量删除联合用药
     *
     * @param
     * @return
     */
    @PostMapping("/batchDelUnionUseDrug")
    @ApiOperation(value = "批量删除联合用药", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:delUnionUseDrug')")
    public CommonResponse<Void> batchDelUnionUseDrug(@RequestBody List<String> prescriptionSns) {
        prescriptionService.batchDelUnionUseDrug(prescriptionSns);
        return CommonResponse.success();
    }

    @PostMapping("/batch/updateUseState")
    @ApiOperation(value = "批量修改协定方使用状态", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:updateUseState')")
    public CommonResponse<BatchOperationPrescriptionResponse> batchUpdateUseState(@RequestBody BatchOperationPrescriptionRequest request) {
        request.setOperatorUserId(UserUtils.getUser().getId());
        request.setOperatorUserName(UserUtils.getUserName());
        BatchOperationPrescriptionResponse data = prescriptionFeignClient.batchUpdateUseState(request).getData();
        return CommonResponse.success(data);
    }

    /**
     * 根据关键字搜索药品
     *
     * @param querySkuDetailByNameReq
     * @return
     */
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:query:medicine')")
    @PostMapping("/query/medicine")
    public ResultVO<List<MedicineDetailInfoVO>> getMedicineDetailByName(@RequestBody @Valid QuerySkuDetailByNameReq querySkuDetailByNameReq) {
        return productBussinessRemoteApi.getMedicineDetailByName(querySkuDetailByNameReq);
    }

    @ApiOperation("操作分页查询")
    @SysLog("操作分页查询")
    @PostMapping("/operationLogList")
    @PreAuthorize("hasPermission(authenticated,'prescription:operation:log')")
    public CommonResponse<PageResult<PrescriptionOperationLogVO>> operationLogList(@RequestBody PrescriptionOperationLogRequest prescriptionOperationLogRequest) {
        return CommonResponse.success(prescriptionFeignClient.operationLogList(prescriptionOperationLogRequest));
    }

    @ApiOperation("操作记录详情")
    @SysLog("操作记录详情")
    @GetMapping("/operationLog")
    @PreAuthorize("hasPermission(authenticated,'prescription:operation:log:detail')")
    public CommonResponse<PrescriptionVO> operationLog(@NotNull(message = "operationId不能为空") Long operationId) {
        return CommonResponse.success(prescriptionFeignClient.operationLog(operationId));
    }

    @ApiOperation("修复历史数据（协定方联合用药）")
    @PostMapping("repairUnionUseDrugForPrescription")
    public Result<Integer> repairUnionUseDrugForPrescription(@RequestBody RepairUnionUseDrugReq req) {
        return prescriptionFeignClient.repairUnionUseDrugForPrescription(req);
    }

    @Deprecated
    @ApiOperation("协定方(联合用药)查询并导出，一次性接口")
    @PostMapping("/exportUnionUseDrug")
    @PreAuthorize("hasPermission(authenticated,'protocol:prescription:export')")
    public void protocolPrescriptionUnionUseDrugExport(@RequestBody QueryPrescriptionRequest request, HttpServletResponse response) throws IOException {
        prescriptionService.protocolPrescriptionUnionUseDrugExport(request, response);
    }
}
