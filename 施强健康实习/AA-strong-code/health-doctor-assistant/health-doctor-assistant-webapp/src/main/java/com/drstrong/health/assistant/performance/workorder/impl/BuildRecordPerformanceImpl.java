package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.BuildRecordArchivePerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.NewRecommendPerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.PatientDiseaseAndHaveFollowUpPerformanceRole;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 建档工单
 *
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType.BUILD_RECORD
 */
@Slf4j
@Component
public class BuildRecordPerformanceImpl extends BaseAbsWorkOrderPerformance {

    /**
     * 私聊有工作痕迹 且建档
     */
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        // 私聊有工作痕迹
        return super.haveWorkRecord(workCompleteMsg, info)
                &&
                WorkOrderPerformanceRoleContext.getStrategyByClazzName(BuildRecordArchivePerformanceRole.class.getName()).reachGoal(workCompleteMsg,info);
    }

    /**
     * 有工作痕迹 &&
     * （
     *  健管/患者 上传有平台随访计划的线下病历
     *  具线上处方
     * ）
     */
    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        boolean get = super.haveWorkRecord(workCompleteMsg,info)
                &&
                (WorkOrderPerformanceRoleContext.getStrategyByClazzName(PatientDiseaseAndHaveFollowUpPerformanceRole.class.getName()).reachGoal(workCompleteMsg,info)
                || WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewRecommendPerformanceRole.class.getName()).reachGoal(workCompleteMsg,info));
        return get? workOrderPointsNum.buildRecordNum : 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.BUILD_RECORD.getCode(), this);
    }
}
