package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.ReserveStatePerformanceRole;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 预约待接诊 预约待确认
 *
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType.ORDER_REGISTER
 */
@Slf4j
@Component
public class OrderRegisterPerformanceImpl extends BaseAbsWorkOrderPerformance {

    /**
     * 预约记录状态更新为已取消/已联系
     * '预约状态 0：待确认 1：已完成  2：已取消 3：待就诊 4：待开方'
     */
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return WorkOrderPerformanceRoleContext.getStrategyByClazzName(ReserveStatePerformanceRole.class.getName()).reachGoal(workCompleteMsg,info);
    }

    /**
     * 预约记录状态更新为已联系
     */
    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.ORDER_REGISTER.getCode(), this);
    }
}
