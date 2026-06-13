package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.PatientDiseaseAndHaveFollowUpDatePerformanceRole;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 待添加复诊日期
 * @see WorkOrderBusinessType
 */
@Slf4j
@Component
public class ToAddFollowupDatePerformanceImpl extends BaseAbsWorkOrderPerformance {

    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return (super.haveWorkRecord(workCompleteMsg,info));
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        boolean get = super.haveWorkRecord(workCompleteMsg,info)
                &&
                WorkOrderPerformanceRoleContext.getStrategyByClazzName(PatientDiseaseAndHaveFollowUpDatePerformanceRole.class.getName()).reachGoal(workCompleteMsg, info);
        return get? workOrderPointsNum.toAddFollowupDate : 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.TO_ADD_FOLLOWUP_DATE.getCode(), this);
    }

}
