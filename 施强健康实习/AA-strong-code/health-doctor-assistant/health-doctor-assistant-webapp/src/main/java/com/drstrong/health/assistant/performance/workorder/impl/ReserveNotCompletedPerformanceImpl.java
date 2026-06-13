package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.ICureFeignClient;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.NewCureReservePerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.ReserveStatePerformanceRole;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 预约未完成
 *
 * @see WorkOrderBusinessType.RESERVE_NOT_COMPLETED
 */
@Slf4j
@Component
public class ReserveNotCompletedPerformanceImpl extends BaseAbsWorkOrderPerformance {

    @Resource
    private ICureFeignClient cureFeignClient;

    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return (super.haveWorkRecord(workCompleteMsg,info)
                || Arrays.asList(1,2,4).contains(getReserveState(info)));
    }

    /**
     * 查询预约状态
     * 0：待确认 1：已完成  2：已取消 3：待就诊 4：待开方
     * @param info
     * @return Integer
     */
    private Integer getReserveState(HealthExtraInfo info) {
        Long cureReserveId = info.getCureReserveId();
        log.info("【建管绩效】-【预约未完成】-【有效工单判断】通过预约单号查询预约单状态 cureReserveId:{}", cureReserveId);
        Result<Integer> result;
        try {
            result = cureFeignClient.getReserveState(cureReserveId);
        } catch (Exception e) {
            log.error("【建管绩效】-【预约未完成】-【有效工单判断】通过预约单号查询预约单状态失败！！ cureReserveId:{}", cureReserveId);
            throw new BusinessException("通过预约单号查询预约单状态失败");
        }
        return result.getData();
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return  WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewCureReservePerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
                ? workOrderPointsNum.reserveNotCompletedNum : 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.RESERVE_NOT_COMPLETED.getCode(), this);
    }
}
