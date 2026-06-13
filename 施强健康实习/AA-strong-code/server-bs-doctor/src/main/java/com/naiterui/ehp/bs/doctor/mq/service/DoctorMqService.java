package com.naiterui.ehp.bs.doctor.mq.service;

import com.drstrong.health.common.mq.CommonMqMsg;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.mq.ExpiredExitGroupMqMsg;

/**
 * 事件中心回调service层
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
public interface DoctorMqService {


    /**
     * 用药周期结束后24h发送疗效跟踪表
     */
    void curativeEffect(DoctorAssistantMqMsg doctorAssistantMqMsg);

    /**
     * 用药周期结束，发送工单消息取消人工回访
     */
    void expireVisit(DoctorAssistantMqMsg doctorAssistantMqMsg);

    /**
     * 用药周期中期，提醒健管进行人工回访
     */
    void returnVisit(DoctorAssistantMqMsg doctorAssistantMqMsg);

    /**
     * 量表发送，患者未填写确认
     */
    void scaleConfirm(DoctorAssistantMqMsg doctorAssistantMqMsg);

    void expiredExitGroup(ExpiredExitGroupMqMsg expiredExitGroupMqMsg);

    void doctorTeamRead(CommonMqMsg mqMsg);
}
