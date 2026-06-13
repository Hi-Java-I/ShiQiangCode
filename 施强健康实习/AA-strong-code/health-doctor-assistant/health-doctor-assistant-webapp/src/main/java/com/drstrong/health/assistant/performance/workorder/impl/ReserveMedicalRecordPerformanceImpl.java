package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.NewPatientDiseasePerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.NewRecommendPerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.PatientDiseaseAndHaveFollowUpPerformanceRole;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 预约病历工单  诊后上传病历
 *
 * @see WorkOrderBusinessType.RESERVE_MEDICAL_RECORD
 */
@Slf4j
@Component
public class ReserveMedicalRecordPerformanceImpl extends BaseAbsWorkOrderPerformance {

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        // 有工作痕迹
        return haveWorkRecord(workCompleteMsg,info)
                && WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewPatientDiseasePerformanceRole.class.getName()).reachGoal(workCompleteMsg, info);
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        boolean get = super.haveWorkRecord(workCompleteMsg,info)
                &&
                (WorkOrderPerformanceRoleContext.getStrategyByClazzName(PatientDiseaseAndHaveFollowUpPerformanceRole.class.getName()).reachGoal(workCompleteMsg,info)
                        || WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewRecommendPerformanceRole.class.getName()).reachGoal(workCompleteMsg,info));
        return get ? workOrderPointsNum.reserveMedicalRecordNum : 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.RESERVE_MEDICAL_RECORD.getCode(), this);
    }
}
