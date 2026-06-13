package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.RecommendNewAndBuyPerformanceRole;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 疗效跟踪(待推送)工单
 *
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType.FOLLOWING_PUSH
 */
@Slf4j
@Component
public class FollowingPushPerformanceImpl extends BaseAbsWorkOrderPerformance {


    /**
     * 健管已推送疗效跟踪卡片
     * 或
     * 已勾选疗效跟踪结果
     * 或
     * 群聊/私聊有工作痕迹
     */
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return haveWorkRecord(workCompleteMsg,info);
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        boolean get =  haveWorkRecord(workCompleteMsg,info) &&
                WorkOrderPerformanceRoleContext.getStrategyByClazzName(RecommendNewAndBuyPerformanceRole.class.getName()).reachGoal(workCompleteMsg, info);
        return get? workOrderPointsNum.followingPush :0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.FOLLOWING_PUSH.getCode(), this);
    }
}
