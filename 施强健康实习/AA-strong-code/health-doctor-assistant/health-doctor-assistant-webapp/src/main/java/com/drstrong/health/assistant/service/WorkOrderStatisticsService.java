package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.model.request.WorkOrderSettlementReq;
import com.drstrong.health.assistant.model.response.WorkOrderSettlementVo;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/8/31 15:01
 */
public interface WorkOrderStatisticsService {

    Result<PageResult<WorkOrderSettlementVo>> listCompleteWorkOrder(WorkOrderSettlementReq req);

    Result<PageResult<WorkOrderSettlementVo>> listSatisfiedCntWorkOrder(WorkOrderSettlementReq req);

    Result<PageResult<WorkOrderSettlementVo>> listBenefitAmountWorkOrder(WorkOrderSettlementReq req);

    Result<PageResult<WorkOrderSettlementVo>> listExcellentCase(WorkOrderSettlementReq req);

    Result<PageResult<WorkOrderSettlementVo>> listDisSatisfiedCntWorkOrder(WorkOrderSettlementReq req);

    Result<PageResult<WorkOrderSettlementVo>> listMoreThreeRollback(WorkOrderSettlementReq req);

    void healthManageWarnPushJob();

}
