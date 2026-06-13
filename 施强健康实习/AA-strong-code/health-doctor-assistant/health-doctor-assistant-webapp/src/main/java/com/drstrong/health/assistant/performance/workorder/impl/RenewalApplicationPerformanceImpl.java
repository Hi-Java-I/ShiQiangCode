package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.*;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 续方预处理工单
 *
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType.RENEWAL_APPLICATION
 */
@Slf4j
@Component
public class RenewalApplicationPerformanceImpl extends BaseAbsWorkOrderPerformance {


    @Resource
    private MedicationRequireStatusPerformanceRole medicationRequireStatusPerformanceRole;
    /**
     * 群聊/私聊中工作痕迹
     * 或
     * BD点击取消续方申请
     */
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return haveWorkRecord(workCompleteMsg, info) && (
//                        WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewCurePerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
//                        ||
                        medicationRequireStatusPerformanceRole.reachGoalByStatus(workCompleteMsg, info, Arrays.asList(MedicationRequireStatusPerformanceRole.APPLY_STATUS_REPEAT,MedicationRequireStatusPerformanceRole.APPLY_STATUS_SUSPEND))
                        ||
                        WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewRecommendPerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
        );
    }

    /**
     * 医生同意/修改发送续方 (经黄婧确认就是该续方申请成功续方)
     * 或
     * 开具新处方
     */
    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        boolean get = haveWorkRecord(workCompleteMsg, info) && (
                WorkOrderPerformanceRoleContext.getStrategyByClazzName(MedicationRequireStatusPerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
                        ||
                        WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewRecommendPerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
        ) && (
                WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewMedicationRequirePerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
                        ||
                        WorkOrderPerformanceRoleContext.getStrategyByClazzName(RecommendNewAndBuyPerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
        );
        return get? workOrderPointsNum.renewalApplicationNum : 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.RENEWAL_APPLICATION.getCode(), this);
    }
}
