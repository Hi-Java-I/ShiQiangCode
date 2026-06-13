package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext;
import com.drstrong.health.assistant.performance.role.impl.CurePerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.RecommendNewAndBuyPerformanceRole;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 待接诊工单
 *
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType.WAIT_RECEIVE
 */
@Slf4j
@Component
public class WaitReceivePerformanceImpl extends BaseAbsWorkOrderPerformance {


    /**
     * 医生接诊/医生拒诊/自动拒诊
     * ｜｜ 群聊/私聊有工作痕迹
     * 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊
     * 1进行中、2问诊结束、3超时自动取消，4医生手动取消，21医生主动关闭，22医生拒诊，23医生超时未接诊 算有效工单
     */
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
       return super.haveWorkRecord(workCompleteMsg, info)
               ||
               WorkOrderPerformanceRoleContext.getStrategyByClazzName(CurePerformanceRole.class.getName()).reachGoal(workCompleteMsg,info);
    }

    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        boolean get =  ( haveWorkRecord(workCompleteMsg,info)
                || WorkOrderPerformanceRoleContext.getStrategyByClazzName(CurePerformanceRole.class.getName()).reachGoal(workCompleteMsg,info) )
                && WorkOrderPerformanceRoleContext.getStrategyByClazzName(RecommendNewAndBuyPerformanceRole.class.getName()).reachGoal(workCompleteMsg,info);
        return get?workOrderPointsNum.waitReceive :0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.WAIT_RECEIVE.getCode(), this);
    }
}
