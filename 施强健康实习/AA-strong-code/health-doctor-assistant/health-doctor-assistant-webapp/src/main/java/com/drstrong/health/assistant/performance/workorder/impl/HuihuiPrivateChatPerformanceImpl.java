package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.BuildRecordArchivePerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.NewRecommendPerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.RecommendNewAndBuyPerformanceRole;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 私聊工单
 *
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT
 */
@Slf4j
@Component
public class HuihuiPrivateChatPerformanceImpl extends BaseAbsWorkOrderPerformance {
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return haveWorkRecord(workCompleteMsg,info);
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        boolean get =  haveWorkRecord(workCompleteMsg,info)
                && WorkOrderPerformanceRoleContext.getStrategyByClazzName(RecommendNewAndBuyPerformanceRole.class.getName()).reachGoal(workCompleteMsg,info);
        return get? workOrderPointsNum.huihuiPrivateChatNum : 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(), this);
    }
}
