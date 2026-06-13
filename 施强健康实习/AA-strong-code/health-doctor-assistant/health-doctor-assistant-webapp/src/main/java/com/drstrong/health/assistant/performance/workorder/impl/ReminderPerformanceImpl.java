package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.*;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 复诊提醒工单
 *
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType.REMINDER
 */
@Slf4j
@Component
public class ReminderPerformanceImpl extends BaseAbsWorkOrderPerformance {
    @Value("${ReminderPerformanceImpl.tcccTime:20}")
    private Long tcccTime;
    @Resource
    private ChatRecordPerformanceRole chatRecordPerformanceRole;
    @Resource
    private TcccRecordPerformanceRole tcccRecordPerformanceRole;

    /**
     * 群聊/私聊中工作痕迹
     */
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return (this.haveWorkRecord(workCompleteMsg, info)
                &&
                chatRecordPerformanceRole.reachGoalWithUserTypeAndUserId(workCompleteMsg, info, AccountTypeEnum.PATIENT.getValue(), info.getUcPatientId())
        ) ||
                tcccRecordPerformanceRole.reachGoalWithChatTime(workCompleteMsg, info, tcccTime);
    }

    /**
     * 原用药结束时间的用药计划（指线下处方）+1
     * 患者发起问诊（包括线上开方）或预约挂号 +2
     */
    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        boolean get = haveWorkRecord(workCompleteMsg, info) && (
                WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewCurePerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
                        ||
                        WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewMedicationRequirePerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
                        ||
                        WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewCureReservePerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
        );
        return get? workOrderPointsNum.reminderNum : 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.REMINDER.getCode(), this);
    }
}
