package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.FollowUpToConfirmPerformanceRole;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 复诊日期未确认
 * 有工作痕迹 或 医生/患者点击确认或健管点击确认或修改或合并复诊日期
 * @see WorkOrderBusinessType
 */
@Slf4j
@Component
public class FollowupDateUnConfirmPerformanceImpl extends BaseAbsWorkOrderPerformance {

    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return super.haveWorkRecord(workCompleteMsg,info) ||
                WorkOrderPerformanceRoleContext.getStrategyByClazzName(FollowUpToConfirmPerformanceRole.class.getName()).reachGoal(workCompleteMsg,info);
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.FOLLOWUP_DATE_UN_CONFIRM.getCode(), this);
    }
}
