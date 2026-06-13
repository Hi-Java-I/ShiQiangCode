package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.dto.DataAnalyseSumDTO;
import com.drstrong.health.assistant.entity.DaEvaluationWorkOrder;
import com.drstrong.health.assistant.model.request.DaEvaluationWorkOrderReq;
import com.drstrong.health.assistant.model.response.DaEvaluationWorkOrderVo;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationResp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 满意度评价 工单关联表 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-11-07
 */
@Mapper
public interface DaEvaluationWorkOrderMapper extends BaseMapper<DaEvaluationWorkOrder> {

    List<DataAnalyseSumDTO> getDataAnalyseSumDTO(@Param("timeFrom") LocalDateTime timeFrom, @Param("timeTo") LocalDateTime timeTo);

    /**
     * 根据工单ID查找
     * @return 关联关系
     * 只会查出能关联上的工单，满意度主表被删或关联表被删都不会找出来
     */
    List<DaEvaluationWorkOrder> selectByWorkOrderIds(@Param("collection") Collection<Long> collection);

    /**
     * 根据工单id，查询满意度评价列表
     * @param workOrderIds
     * @return
     */
    List<SatisfactionEvaluationResp> listByWorkOrderIds(@Param("workOrderIds") List<Long> workOrderIds);

    List<SatisfactionEvaluationResp> list(@Param("req") DaEvaluationWorkOrderReq daEvaluationWorkOrderReq);

    Integer getUnsatisfiedCount(LocalDateTime startTime, LocalDateTime endTime);

    Integer getSatisfiedCount(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据创建时间查询满意度评价列表（与总数查询保持一致，使用 created_at）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param evaluateResults 评价结果列表（如：1,2 或 4,5）
     * @return 满意度评价列表
     */
    List<SatisfactionEvaluationResp> listByCreatedAt(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("evaluateResults") List<Integer> evaluateResults
    );
}
