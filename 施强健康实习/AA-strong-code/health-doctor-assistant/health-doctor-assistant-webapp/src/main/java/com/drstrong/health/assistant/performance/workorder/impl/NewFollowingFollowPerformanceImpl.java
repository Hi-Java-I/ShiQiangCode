package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.ChatRecordPerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.RecommendNewAndBuyPerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.TcccRecordPerformanceRole;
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
 * 新疗效跟踪工单"
 *
 * @see WorkOrderBusinessType.EFFECTIVENESS_TRACK
 */
@Slf4j
@Component
public class NewFollowingFollowPerformanceImpl extends BaseAbsWorkOrderPerformance {

    @Value("${newFollowingFollowPerformanceImpl.tcccTime:6}")
    private Long tcccTime;

    @Resource
    private TcccRecordPerformanceRole tcccRecordPerformanceRole;

    @Resource
    private ChatRecordPerformanceRole chatRecordPerformanceRole;

    /**
     * 疗效追踪结果为无回复
     * 且
     * 私聊有工作痕迹
     */
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return (this.haveWorkRecord(workCompleteMsg, info)
                &&
                chatRecordPerformanceRole.reachGoalWithUserTypeAndUserId(workCompleteMsg, info, AccountTypeEnum.PATIENT.getValue(), info.getUcPatientId())
        )
                ||
                tcccRecordPerformanceRole.reachGoalWithChatTime(workCompleteMsg, info, tcccTime);
    }

    /**
     * 新疗效跟踪工单无积分奖励
     */
    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.EFFECTIVENESS_TRACK.getCode(), this);
    }
}
