package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 待支付工单
 *
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType.TO_BE_PAY
 */
@Slf4j
@Component
public class ToBePayPerformanceImpl extends BaseAbsWorkOrderPerformance {
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return haveWorkRecord(workCompleteMsg, info);
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.TO_BE_PAY.getCode(), this);
    }
}
