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
 * 复诊日期-未确认
 */
@Component
@Slf4j
public class FollowUpToConfirmPerformanceRole extends BasePerformanceRole {

    @Resource
    private CureFeignPlus cureFeignPlus;

    /**
     * 医生/患者点击确认或健管点击确认或修改或合并复诊日期
     * @param workCompleteMsg
     * @param info
     * @return
     */
    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        Long cureReserveId = info.getCureReserveId();
        CureReserveInfoResponse response = cureFeignPlus.baseDetail(cureReserveId);
        // 状态为待就诊或者已完成时  返回true
        if (response.getReserveState().equals(CureReserveConstant.RESERVE_STATE_TO_CONSULT) || response.getReserveState().equals(CureReserveConstant.RESERVE_STATE_CONSULTED)) {
            log.info("【健管绩效】-【复诊日期未确认】-状态为待就诊或者已完成时  返回true :workCompleteMsgId={}, HealthExtraInfo={}, result={}", workCompleteMsg, info, response);
            return true;
        }
        // 如果是取消状态  返回false
        if (response.getReserveState().equals(CureReserveConstant.RESERVE_STATE_CANCEL)) {
            log.info("【健管绩效】-【复诊日期未确认】-状态如果是取消状态  返回false :workCompleteMsgId={}, HealthExtraInfo={}, result={}", workCompleteMsg, info, response);
            return false;
        }

        // 否则期间修改了说明处理过了
        if (response.getUpdateAt().before(workCompleteMsg.getCompleteTime()) && response.getUpdateAt().after(workCompleteMsg.getDealTime())) {
            // 医生确认必须为1  患者确认不能为2
            if (CureReserveInfoResponse.CONFIRM_TYPE_AGREE.equals(response.getDoctorConfirmType())
                    && !CureReserveInfoResponse.CONFIRM_TYPE_REFUSE.equals(response.getPatientConfirmType())) {
                log.info("【健管绩效】-【复诊日期未确认】-状态 医生确认必须为1  患者确认不能为2  返回true :workCompleteMsgId={}, HealthExtraInfo={}, result={}", workCompleteMsg, info, response);
                return true;
            }
        }
        log.info("【健管绩效】-【复诊日期未确认】-其他情况  返回false :workCompleteMsgId={}, HealthExtraInfo={}, result={}", workCompleteMsg, info, response);
        return false;
    }

}
