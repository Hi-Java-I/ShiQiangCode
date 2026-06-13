package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.NewPatientDiseasePerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.NewRecommendPerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.SupplementMedicalRecordPerformanceRole;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 补充诊疗记录
 * @see WorkOrderBusinessType
 */
@Slf4j
@Component
public class SupplementMedicalRecordPerformanceImpl extends BaseAbsWorkOrderPerformance {

    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return (super.haveWorkRecord(workCompleteMsg, info)
                &&
                (WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewPatientDiseasePerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
                                || WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewRecommendPerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
                ));
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        boolean get = super.haveWorkRecord(workCompleteMsg,info)
                &&
                (WorkOrderPerformanceRoleContext.getStrategyByClazzName(SupplementMedicalRecordPerformanceRole.class.getName()).reachGoal(workCompleteMsg,info)
                        || WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewRecommendPerformanceRole.class.getName()).reachGoal(workCompleteMsg,info));
        return get? workOrderPointsNum.supplementMedicalRecord : 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode(), this);
    }

}
