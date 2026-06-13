package com.drstrong.health.assistant.controller;


import cn.strong.letao.work.order.model.request.query.QueryBdWorkOrderPageReq;
import cn.strong.letao.work.order.model.request.query.QueryWorkInfoPage;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.request.transfer.TransferEventReq;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.assistant.bo.EfficacyFeedbackBO;
import com.drstrong.health.assistant.model.request.ProcessHistoricalDataRequest;
import com.drstrong.health.assistant.model.request.docking.event.WorkOrderBaseRequest;
import com.drstrong.health.assistant.model.request.workOrder.*;
import com.drstrong.health.assistant.model.response.*;
import com.drstrong.health.assistant.model.request.*;
import com.drstrong.health.assistant.model.response.dataStatistics.PerformanceIndicatorsResp;
import com.drstrong.health.assistant.model.response.excel.WorkOrderExcel;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskPopResponse;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.assistant.service.WorkOrderQualityProofService;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.WorkOrderBusinessTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.UploadQualityProofRequest;
import com.drstrong.health.common.utils.UserUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/workOrderCenter")
@Api(tags = "工单中心")
@Slf4j
public class WorkOrderCenterController {

    @Autowired
    IWorkOrderService workOrderService;

    @Resource
    private WorkOrderQualityProofService workOrderQualityProofService;

    @Deprecated
    @PostMapping("/handle")
    @ApiOperation(value = "处理工单/查询工单会话详情")
    public Result<GroupChatIdVO> handle(@RequestBody WorkOrderBaseRequest request) {
        return workOrderService.handelWorkOrder(request);
    }

    @PostMapping("/pending-work-order/page-list")
    @ApiOperation(value = "待处理工单列表")
    public Result<PageResult<PendingWorkOrderVO>> pendingWorkOrderList(@RequestBody QueryWorkInfoPage request) {
        return workOrderService.getPendingWorkOrderList(request);
    }

    @GetMapping("/pending-work-order/queryCount")
    @ApiOperation(value = "待处理、处理中工单数量")
    public Result<WorkOrderCountVO> queryCount(@RequestParam("erpSn") String erpSn) throws BusinessException {
        return workOrderService.queryCount(erpSn);
    }

    @PostMapping("/processing-work-order/list")
    @ApiOperation(value = "处理中工单列表")
    @Deprecated
    public Result<List<ProcessingWorkOrderVO>> processingWorkOrderList(@RequestBody QueryWorkInfoPage request) {
        return workOrderService.getProcessingWorkOrderList(request);
    }

    @GetMapping("/getGroupInfo")
    @ApiOperation(value = "工单群组信息")
    public Result<ProcessingWorkOrderGroupInfoVO> workOrderGroupInfo(@RequestParam("groupId") String groupId) {
        return workOrderService.getWorkOrderGroupInfo(groupId);
    }

    @GetMapping("/work-order-list/taskId")
    @ApiOperation(value = "工单列表分页-异步-根据 taskId 获取结果")
    public Result<PageResult<LeTaoWorkOrderVO>> asynWorkOrderPageListByTaskId(@RequestParam("taskId") String taskId) {
        return workOrderService.asynWorkOrderPageListByTaskId(taskId);
    }

    @PostMapping("/work-order/page-list/asyn")
    @ApiOperation(value = "工单列表分页-异步")
    public Result<PageResult<LeTaoWorkOrderVO>> asynWorkOrderPageList(@RequestBody WorkOrderInfoQueryReq request) {
        return workOrderService.getAsynWorkOrderPageList(request);
    }

    @PostMapping("/bd-work-order/page-list")
    @ApiOperation("BD工单列表分页")
    public Result<PageResult<BdWorkOrderVO>> bdWorkOrderPageList(@RequestBody QueryBdWorkOrderPageReq request) {
        return workOrderService.getBdWorkOrderPageList(request);
    }

    @PostMapping("/work-order/page-list")
    @ApiOperation(value = "工单列表分页")
    public Result<PageResult<LeTaoWorkOrderVO>> workOrderPageList(@RequestBody WorkOrderInfoQueryReq request) {
        return workOrderService.getWorkOrderPageList(request, null);
    }

    @GetMapping("/work-order/workOrderBusinessTypeDict")
    @ApiOperation(value = "工单类型字典")
    public Result<Map<Integer,String>> workOrderBusinessTypeDict() {
        // 明日就诊与开通预约不属于健管工单
        List<WorkOrderBusinessTypeEnum> list = Arrays.stream(WorkOrderBusinessTypeEnum.values()).filter(value -> value != WorkOrderBusinessTypeEnum.OPEN_RESERVATION && value != WorkOrderBusinessTypeEnum.TOMORROW_CLINIC && value != WorkOrderBusinessTypeEnum.EFFECTIVENESS && value != WorkOrderBusinessTypeEnum.CUSTOM).collect(Collectors.toList());
        Map<Integer,String> dictMap = list.stream().collect(Collectors.toMap(WorkOrderBusinessTypeEnum::getCode,WorkOrderBusinessTypeEnum::getName));
        return Result.success(dictMap);
    }

    @GetMapping("/work-order/workOrderBusinessTypeDictList")
    @ApiOperation(value = "工单类型字典集合")
    public Result<List<WorkOrderBusinessTypeDictVO>> workOrderBusinessTypeDictList() {
        return Result.success(workOrderService.workOrderBusinessTypeDictList());
    }

    @GetMapping("/workOrderDetail")
    @ApiOperation(value = "工单详情")
    public Result<WorkOrderDetailVO> workOrderDetail(@RequestParam("workOrderId") Long workOrderId, @RequestParam(value = "hasAllLog", required = false, defaultValue = "false") Boolean hasAllLog) {
        return workOrderService.getWorkOrderDetailById(workOrderId, hasAllLog);
    }

    @GetMapping("/queryRelationWorkOrder")
    @ApiOperation(value = "获取关联工单")
    public Result<List<LeTaoWorkOrderVO>> queryRelationWorkOrder(@RequestParam("workOrderId") Long workOrderId) {
        return workOrderService.queryRelationWorkOrder(workOrderId);
    }

    @GetMapping("/listWorkOrderProcessTrace")
    @ApiOperation(value = "工单处理痕迹")
    public Result<List<WorkOrderProcessTraceVo>> listWorkOrderProcessTrace(@RequestParam("workOrderId") Long workOrderId,
                                                                           @RequestParam(value = "adSubTaskId", required = false) Long adSubTaskId) {
        return Result.success(workOrderService.listWorkOrderProcessTrace(workOrderId, adSubTaskId, AccountTypeEnum.DOCTOR_ASSISTANT.getValue()));
    }

    @GetMapping("/getPerformanceIndicators")
    @ApiOperation(value = "获取绩效指标")
    public Result<PerformanceIndicatorsResp> getPerformanceIndicators(@RequestParam("workOrderId") Long workOrderId,
                                                                      @RequestParam(value = "adSubTaskRecordId", required = false) Long adSubTaskRecordId) {
        return workOrderService.getPerformanceIndicators(workOrderId, adSubTaskRecordId);
    }

    @GetMapping("/workOrderDetailForFollowupReminder")
    @ApiOperation(value = "工单详情，为复诊提醒父子工单提供")
    public Result<WorkOrderDetailVO> workOrderDetailForFollowupReminder(@RequestParam("subTaskId") Long subTaskId, @RequestParam(value = "hasAllLog", required = false, defaultValue = "false") Boolean hasAllLog, @RequestParam(value = "followBusinessType") Integer followBusinessType) {
        return workOrderService.workOrderDetailForFollowupReminder(subTaskId, hasAllLog, followBusinessType);
    }

    @Deprecated
    @PostMapping("/transferOrder")
    @ApiOperation(value = "转交工单")
    public Result<WorkOrderTransferEventVO> transferOrder(@RequestBody TransferEventReq request) {
        log.info("转交工单 TransferEventReq:{}",request);
        return workOrderService.transferOrderNew(request);
    }

    @GetMapping("/queryRelationOrder")
    @ApiOperation(value = "工单在工作台中存在的关联工单")
    public Result<List<RelationWorkOrderInfoVO>> queryRelationOrder(@RequestParam Long workOrderId) {
        return workOrderService.queryWorkOrderCenterRelationOrder(workOrderId);
    }

    @PostMapping("/work-order-list/export")
    @ApiOperation("工单列表查询并导出")
    public void workOrderExport(@RequestBody WorkOrderInfoQueryReq req, HttpServletResponse response) throws IOException {
        List<WorkOrderExcel> workOrderExcels = workOrderService.exportWorkOrder(req);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //防止中文乱码
        String fileName = URLEncoder.encode("工单导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), WorkOrderExcel.class).sheet("工单导出明细").doWrite(workOrderExcels);
    }

    // 已废弃/v2/queryPendingWorkOrderList
    @Deprecated
    @PostMapping("/queryPendingWorkOrderList")
    @ApiOperation(value = "待处理工单+等待分配的工单列表")
    public Result<PendingPageVO> queryPendingWorkOrderList() {
        return Result.success(workOrderService.queryPendingWorkOrderList());
    }

    // 已废弃，使用/v2/queryProcessingWorkOrderList
    @Deprecated
    // 替换/processing-work-order/list
    @PostMapping("/queryProcessingWorkOrderList")
    @ApiOperation(value = "处理中工单列表")
    public Result<List<ProcessingWorkOrderVO>> queryProcessingWorkOrderList(@RequestBody QueryWorkInfoPage request) {
        return workOrderService.queryProcessingWorkOrderList(request);
    }

    @PostMapping("/v2/queryPendingWorkOrderList")
    @ApiOperation(value = "待处理工单+等待分配的工单列表")
    public Result<PendingPageVO> queryPendingWorkOrderListV2() {
        return Result.success(workOrderService.queryPendingWorkOrderListV2());
    }

    // 替换/processing-work-order/list
    @PostMapping("/v2/queryProcessingWorkOrderList")
    @ApiOperation(value = "处理中工单列表")
    public Result<ProcessingWorkOrderV2VO> queryProcessingWorkOrderListV2(@RequestBody QueryWorkInfoPage request) {
        return workOrderService.queryProcessingWorkOrderListV2(request);
    }


//----------------------------------以下V2版本为2023-12-05健管工单机制优化重构接口---------------------------------------

    @PostMapping("/v2/getGroupInfo")
    @ApiOperation(value = "处理中工单页面信息")
    public Result<ProcessingWorkOrderGroupInfoVO> getGroupInfoV2(@RequestParam("groupId") String groupId) {
        Ensure.that(groupId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return workOrderService.getGroupInfoV2(groupId);
    }

    @PostMapping("/v2/handle")
    @ApiOperation(value = "处理工单/查询工单会话详情")
    public Result<GroupChatIdVO> handleV2(@RequestBody HandleOrderV2Request request) {
        return workOrderService.handelWorkOrderV2(request, UserUtil.getUserId());
    }

    @PostMapping("/v2/handle/checkRollbackBeforeHandle")
    @ApiOperation(value = "处理工单前校验是否需要回滚")
    public Result<CheckRollbackBeforeHandleVO> checkRollbackBeforeHandle(@RequestBody HandleOrderV2Request request) {
        return workOrderService.checkRollbackBeforeHandle(request);
    }

    @PostMapping("/v2/transferOrder")
    @ApiOperation(value = "转交工单")
    public Result<OperateWorkOrderReturnVO> transferOrderV2(@RequestBody TransferOrderV2Request request) {
        log.info("转交工单 TransferOrderV2Request:{}",request);
        return workOrderService.transferOrderV2(request);
    }

    @PostMapping("/v2/finish")
    @ApiOperation(value = "完成工单")
    public Result<FinishWorkOrderReturnVO> finishV2(@RequestBody FinishOrderV2Request request) {
        return workOrderService.finishV2(request);
    }
    @PostMapping("/v2/finish/pre-check")
    @ApiOperation(value = "判断群组消息是否已读")
    public Result<FinishPreCheckResponse> checkIfCanFinish(@RequestBody FinishPreCheckRequest request) {
        // 这里调用业务逻辑层处理逻辑
       return workOrderService.checkIfCanFinish(request);

    }


    @PostMapping("/suspend")
    @ApiOperation(value = "挂起工单")
    public Result<SuspendResponse> suspend(@RequestBody @Valid SuspendRequest request) {
        return workOrderService.suspend(request);
    }

    @GetMapping("/getStateByWorkOrderId")
    @ApiOperation(value = "根据工单id获取状态")
    public Result<Integer> getStateByWorkOrderId(@RequestParam("workOrderId") Long workOrderId) {
        return Result.success(workOrderService.getStateByWorkOrderId(workOrderId));
    }

    @PostMapping("/getIsHaveDoingWorkOrderByUserId")
    @ApiOperation(value = "根据用户信息查询当前健管是否存在处理中的工单")
    public Result<Integer> getIsHaveDoingWorkOrderByUserId(@RequestBody QueryHaveDoingWorkOrderRequest request) {
        return Result.success(workOrderService.getIsHaveDoingWorkOrderByUserId(request));
    }

    @PostMapping("/getOneWorkOrder")
    @ApiOperation(value = "手动获取缓存池内工单")
    public Result<Void> getOneWorkOrder() {
        workOrderService.getOneWorkOrder();
        return Result.success();
    }

    @GetMapping("/allocateByWorkOrderId")
    public Result<Void> allocateByWorkOrderId(@RequestParam("workOrderId") Long workOrderId, @RequestParam("erpId") String erpId) {
        workOrderService.allocateByWorkOrderId(workOrderId, erpId);
        return Result.success();
    }

    @PostMapping("/v2/workOrderRemark")
    @ApiOperation(value = "业务——新增工单备注功能")
    public Result<Void> workOrderRemark(@RequestBody WorkOrderRemarkRequest request) {
        Ensure.that(request).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return workOrderService.workOrderRemark(request);
    }


    @PostMapping("/processHistoricalData")
    @ApiOperation(value = "处理数据退出群聊")
    public Result<Void> processHistoricalData(@RequestBody ProcessHistoricalDataRequest request) {
        return workOrderService.processHistoricalData(request);
    }

    @GetMapping("/subTaskPopWindow")
    @ApiOperation(value = "查询复诊提醒工单保障弹窗措施")
    public Result<WorkOrderSubTaskPopResponse> subTaskPopWindow(@RequestParam("workOrderId") Long workOrderId) {
        return workOrderService.subTaskPopWindow(workOrderId);
    }

    @ApiOperation(value = "健管提交疗效反馈工单结果")
    @PostMapping("/doctorAssistantSubmitFeedback")
    public Result<Void> doctorAssistantSubmitFeedback(@RequestBody @Valid EfficacyFeedbackBO bo) {
        return workOrderService.doctorAssistantSubmitFeedback(bo);
    }

    @GetMapping("/queryQualityTraceDetection")
    @ApiOperation(value = "查询复诊提醒工单子待办痕迹/触达情况（实时）")
    public Result<QualityTraceDetectionVO> queryQualityTraceDetection(@RequestParam("workOrderId") Long workOrderId,
                                                                      @RequestParam(value = "adSubTaskId", required = false) Long adSubTaskId,
                                                                      @RequestParam("operationBehavior") Integer operationBehavior,
                                                                      @RequestParam("ucUserId") Long ucUserId) {
        return Result.success(workOrderService.queryQualityTraceDetection(workOrderId, adSubTaskId, operationBehavior, ucUserId));
    }

    @GetMapping("/querySolidifyQualityTraceDetection")
    @ApiOperation(value = "查询复诊提醒工单子待办痕迹接口（健管-bd工单列表，固化）")
    public Result<List<WorkOrderProcessTraceVo>> querySolidifyQualityTraceDetection(@RequestParam("workOrderId") Long workOrderId,
                                                                                    @RequestParam("adSubTaskId") Long adSubTaskId) {
        return Result.success(workOrderService.querySolidifyQualityTraceDetection(workOrderId, adSubTaskId, AccountTypeEnum.ASSISTANT.getValue()));
    }

    @PostMapping("/uploadQualityProof")
    @ApiOperation("上传凭证接口")
    public Result<Boolean> uploadQualityProof(@RequestBody UploadQualityProofRequest request) {
        return Result.success(workOrderQualityProofService.uploadQualityProof(request));
    }

    @GetMapping("/queryQualityInspectionProof")
    @ApiOperation("查询工单质检结果（有凭证）")
    public Result<List<WorkOrderQualityInspectionResponse>> queryQualityInspectionProof(@RequestParam(value = "workOrderId", required = false) Long workOrderId,
                                                                                     @RequestParam(value = "adSubTaskId", required = true) Long adSubTaskId) {
        return Result.success(workOrderQualityProofService.queryQualityInspectionProof(workOrderId, adSubTaskId));
    }

    /**
     * @param proofId 凭证ID
     * @param examineStatus 审核状态，0通过，1未通过
     * @return
     */
    @PostMapping("/approveQualityInspectionProof")
    @ApiOperation("审核工单质检凭证")
    public Result<Void> approveQualityInspectionProof(@RequestParam("proofId") Long proofId,
                                                      @RequestParam("examineStatus") Integer examineStatus) {
        workOrderQualityProofService.approveQualityInspectionProof(proofId, examineStatus);
        return Result.success();
    }

}
