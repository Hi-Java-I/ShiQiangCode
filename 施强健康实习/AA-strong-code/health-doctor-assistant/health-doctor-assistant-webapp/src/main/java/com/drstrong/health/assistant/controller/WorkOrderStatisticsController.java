package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.request.WorkOrderSettlementReq;
import com.drstrong.health.assistant.model.response.WorkOrderSettlementVo;
import com.drstrong.health.assistant.service.WorkOrderStatisticsService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Author: zsy
 * @Date: 2024/8/31 14:59
 */
@RestController
@RequestMapping("/workOrderStatistics")
@Api(tags = "工单统计")
public class WorkOrderStatisticsController {

    @Resource
    private WorkOrderStatisticsService workOrderStatisticsService;

    @PostMapping("/listCompleteWorkOrder")
    @ApiOperation(value = "获取完成工单")
    public Result<PageResult<WorkOrderSettlementVo>> listCompleteWorkOrder(@RequestBody WorkOrderSettlementReq req) {
        return workOrderStatisticsService.listCompleteWorkOrder(req);
    }

    @PostMapping("/listSatisfiedCnt")
    @ApiOperation(value = "获取满意工单")
    public Result<PageResult<WorkOrderSettlementVo>> listSatisfiedCntWorkOrder(@RequestBody WorkOrderSettlementReq req) {
        return workOrderStatisticsService.listSatisfiedCntWorkOrder(req);
    }

    @PostMapping("/listDisSatisfiedCnt")
    @ApiOperation(value = "获取不满意工单")
    public Result<PageResult<WorkOrderSettlementVo>> listDisSatisfiedCntWorkOrder(@RequestBody WorkOrderSettlementReq req) {
        return workOrderStatisticsService.listDisSatisfiedCntWorkOrder(req);
    }


    @PostMapping("/listBenefitAmountWorkOrder")
    @ApiOperation(value = "获取效益金额工单")
    public Result<PageResult<WorkOrderSettlementVo>> listBenefitAmountWorkOrder(@RequestBody WorkOrderSettlementReq req) {
        return workOrderStatisticsService.listBenefitAmountWorkOrder(req);
    }

    @PostMapping("/listExcellentCase")
    @ApiOperation(value = "获取优秀案例工单")
    public Result<PageResult<WorkOrderSettlementVo>> listExcellentCase(@RequestBody WorkOrderSettlementReq req) {
        return workOrderStatisticsService.listExcellentCase(req);
    }

    @PostMapping("/listMoreThreeRollback")
    @ApiOperation(value = "获取回滚超三次")
    public Result<PageResult<WorkOrderSettlementVo>> listMoreThreeRollback(@RequestBody WorkOrderSettlementReq req) {
        return workOrderStatisticsService.listMoreThreeRollback(req);
    }

}
