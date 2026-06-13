package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.FollowUpTrackPerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.NewReservePerformanceRole;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 复诊跟踪
 *
 * @see WorkOrderBusinessType
 */
@Slf4j
@Component
public class FollowupTrackPerformanceImpl extends BaseAbsWorkOrderPerformance {

    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        /**
         * 复诊跟踪有效性：
         * 有工作痕迹 且
         * （患者确认患者已复诊或修改复诊日期时间 或 确认已复诊开启下一复诊周期(即上传门诊病历确认复诊日期或开方确认复诊日期或续方确认复诊日期)）
         */
        return super.haveWorkRecord(workCompleteMsg, info) && (WorkOrderPerformanceRoleContext.getStrategyByClazzName(FollowUpTrackPerformanceRole.class.getName()).reachGoal(workCompleteMsg, info)
        );
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        /**
         * 复诊跟踪积分绩效：
         * +2
         * 有工作痕迹且
         * 1. 上传门诊病历确认复诊日期
         * 2. 开方确认复诊日期
         * 3. 续方确认复诊日期
         * 翻译：健管处理工单期间，医患新增了一条待就诊的预约单
         */
        boolean get = super.haveWorkRecord(workCompleteMsg, info)
                &&
                (WorkOrderPerformanceRoleContext.getStrategyByClazzName(NewReservePerformanceRole.class.getName()).reachGoal(workCompleteMsg, info));
        return get ? workOrderPointsNum.followupTrack : 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.FOLLOWUP_TRACK.getCode(), this);
    }

}
