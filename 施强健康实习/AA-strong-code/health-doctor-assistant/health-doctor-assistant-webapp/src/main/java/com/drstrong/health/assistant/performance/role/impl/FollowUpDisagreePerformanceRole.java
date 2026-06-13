package com.drstrong.health.assistant.performance.role.impl;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 复诊日期-不同意
 */
@Component
@Slf4j
public class FollowUpDisagreePerformanceRole extends BasePerformanceRole {

    @Resource
    private CureFeignPlus cureFeignPlus;

    /**
     * 健管点击确认或修改或合并复诊日期
     * @param workCompleteMsg
     * @param info
     * @return
     */
    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        Long cureReserveId = info.getCureReserveId();
        log.info("【健管绩效】-【复诊日期-不同意】-【有效工单判断】通过预约单id查询预约单状态 :{}", cureReserveId);
        CureReserveInfoResponse response = cureFeignPlus.baseDetail(cureReserveId);
        // 状态为待就诊或者已完成时  返回true
        if (response.getReserveState().equals(CureReserveConstant.RESERVE_STATE_TO_CONSULT) || response.getReserveState().equals(CureReserveConstant.RESERVE_STATE_CONSULTED)) {
            return true;
        }
        return false;
    }

}
