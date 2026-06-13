package com.naiterui.ehp.bs.patient.mq.service;

import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.drstrong.health.common.mq.wechat.WechatTextMessage;

/**
 * 事件中心回调service层
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
public interface PatientMqService {

    /**
     * 微信公众号小程序消息回调发送
     */
    void weChatMessage(WeChatMqMsg weChatMqMsg);

    /**
     * 患者建档工单回调
     * @param fillHealthInfoMsg
     */
    void createFillHealthInfoMessage(FillHealthInfoMqMsg fillHealthInfoMsg);


    /**
     * 发送健康信息
     * @param sendHealthInfoMqMsg
     */
    void sendHealthInfo(SendHealthInfoMqMsg sendHealthInfoMqMsg);

    void healthInfo3hCheck(HealthInfoCheckMqMsg healthInfoCheckMqMsg);

    void healthInfoSecondDayCheck(HealthInfoCheckMqMsg healthInfoCheckMqMsg);

    void healthInfoBDWorkOrderCheck(FillHealthInfoMqMsg fillHealthInfoMqMsg);


    void dealHealthInfoMsg(WechatTextMessage wechatTextMessage);

    boolean sendPreOfflineMsg(WechatTextMessage wechatTextMessage);

    void dealImproveInformationMsg(WechatTextMessage wechatTextMessage);

    void dealReserveDoctorAdviceRemindMsg(WechatTextMessage wechatTextMessage);

    void buildAndSendReserveDoctorAdviceRemindMsg(ReserveDoctorAdviceRemindMqMsg reserveDoctorAdviceRemindMqMsg);

    boolean validateTime();

    void invitePreOffLineMsg(InvitePreOffLineMqMsg invitePreOffLineMqMsg);

    void sendReminderTemplateMsg(SendReminderTemplateMqMsg sendReminderTemplateMqMsg);

    void checkIsArchiveMsg(CheckIsArchiveMqMsg checkIsArchiveMqMsg);

    void sendUpLoadInfo(WechatTextMessage wechatTextMessage);

    void handlePatientBacklog(PatientBacklogMqMsg patientBacklogMqMsg);

    void handlePatientNoticeRecordSave(PatientNoticeRecordMqMsg msg);

    /**
     * 更新患者基础信息，带分布式锁的限制
     * @param updatePatientBaseInfoMqMsg
     * @author liuqiuyi
     * @date 2025/8/17 21:51
     */
    void updateBaseInfoAsLock(UpdatePatientBaseInfoMqMsg updatePatientBaseInfoMqMsg);

    /**
     * 更新患者基础信息
     * @param updatePatientBaseInfoMqMsg
     * @author liuqiuyi
     * @date 2025/8/17 21:51
     */
    void updateBaseInfo(UpdatePatientBaseInfoMqMsg updatePatientBaseInfoMqMsg);

    void patientProfileSaveOrUpdate(PatientProfileSaveOrUpdateMqMsg msg);
}
