package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.IFollowFeignClient;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 随访确认工单
 *
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType.FOLLOW_UP_CONFIRM
 */
@Slf4j
@Component
public class FollowUpConfirmPerformanceImpl extends BaseAbsWorkOrderPerformance {

    @Resource
    private IFollowFeignClient followFeignClient;

    /**
     * 多个并行的随访计划情况消失
     */
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return followFeignClient.getEffectiveFollowUpPlanCountByUcPatientId(info.getUcPatientId()).getData() < 2;
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.FOLLOW_UP_CONFIRM.getCode(), this);
    }
}
