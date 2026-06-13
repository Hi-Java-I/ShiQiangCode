package com.drstrong.health.assistant.service;

import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.DaEvaluationWorkOrder;
import com.drstrong.health.assistant.entity.DaSatisfactionEvaluation;
import com.drstrong.health.assistant.model.request.DaEvaluationWorkOrderReq;
import com.drstrong.health.assistant.model.response.DaEvaluationWorkOrderVo;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationResp;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 满意度评价 工单关联表 服务类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-11-07
 */
public interface DaEvaluationWorkOrderService extends IService<DaEvaluationWorkOrder> {

    void saveDaEvaluationWorkOrderByWorkOrderInfoRespDtoListAndDaSatisfactionEvaluation(List<WorkOrderInfoRespDto> workOrderInfoRespDtos, DaSatisfactionEvaluation evaluation);

    /**
     * 根据工单ID查找
     * @return 关联关系
     * 只会查出能关联上的工单，满意度主表被删或关联表被删都不会找出来
     */
    List<DaEvaluationWorkOrder> selectByWorkOrderIds(Collection<Long> collection);

    List<SatisfactionEvaluationResp> listByWorkOrderIds(List<Long> workOrderIds);

    List<SatisfactionEvaluationResp> list(DaEvaluationWorkOrderReq daEvaluationWorkOrderReq);

    int getUnsatisfiedCount(
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    int getSatisfiedCount(
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    /**
     * 根据创建时间查询满意度评价列表（与总数查询保持一致，使用 created_at）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param evaluateResults 评价结果列表（如：1,2 或 4,5）
     * @return 满意度评价列表
     */
    List<SatisfactionEvaluationResp> listByCreatedAt(
            LocalDateTime startTime,
            LocalDateTime endTime,
            List<Integer> evaluateResults
    );

}
