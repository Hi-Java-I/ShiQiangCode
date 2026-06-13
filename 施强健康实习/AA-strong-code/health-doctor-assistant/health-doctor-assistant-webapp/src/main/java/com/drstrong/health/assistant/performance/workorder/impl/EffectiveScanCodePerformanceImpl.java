package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.EffectiveScanCodePerformanceRole;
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
 * 有效扫码
 * @see WorkOrderBusinessType
 */
@Slf4j
@Component
public class EffectiveScanCodePerformanceImpl extends BaseAbsWorkOrderPerformance {

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return super.haveWorkRecord(workCompleteMsg,info) || cureFeignPlus.existWriteOffRecord(workCompleteMsg.getId());
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        boolean get = WorkOrderPerformanceRoleContext.getStrategyByClazzName(EffectiveScanCodePerformanceRole.class.getName()).reachGoal(workCompleteMsg,info);
        return get? workOrderPointsNum.effectiveScanCode : 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.EFFECTIVE_SCAN_CODE.getCode(), this);
    }

}
