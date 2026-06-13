package com.drstrong.health.assistant.performance.role.impl;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 判断有效扫码，有核销预约单且有下次复诊日期
 */
@Component
@Slf4j
public class EffectiveScanCodePerformanceRole extends BasePerformanceRole {

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        Boolean reachGoalFlag = cureFeignPlus.existWriteOffRecord(workCompleteMsg.getId());
        CureReserveOrderNewRequest reserveOrderNewRequest = new CureReserveOrderNewRequest();
        reserveOrderNewRequest.setUcDoctorId(info.getUcDoctorId());
        reserveOrderNewRequest.setUcPatientId(info.getUcPatientId());
        reserveOrderNewRequest.setUcUserId(workCompleteMsg.getUcCompleteDoctorAssistantId());
        reserveOrderNewRequest.setCreatedAtFrom(workCompleteMsg.getCreatedOn());
        reserveOrderNewRequest.setCreatedAtTo(workCompleteMsg.getCompleteTime());
        reachGoalFlag = reachGoalFlag && cureFeignPlus.existReserveByUcUserIdAndTime(reserveOrderNewRequest);
        return reachGoalFlag;
    }
}
