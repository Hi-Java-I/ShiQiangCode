package com.drstrong.health.cure.mq.service;


import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.business.SupplementMedicalRecordCreateMqMsg;

/**
 * 事件中心回调service层
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/29
 */
public interface CureMqService {

    /**
     * 医生拒诊，设置提醒事件
     */
    void remindEvent(ConsultRemindEventMqMsg msg);

    /**
     * 医生拒诊，设置提醒事件【新】
     */
    void remindEventNew(ConsultRemindEventMqMsg msg);

    /**
     * 超过2h预约单未联系
     */
    void appointment2hNotContacted(DoctorAssistantMqMsg doctorAssistantMqMsg);

    /**
     * 问诊正式开始后，如果医生不主动关闭，24小时后自动关闭
     */
    void consult24hAutoClose(ConsultCureMqMsg consultCureMqMsg);

    /**
     * 问诊开始后，处理医生60分钟未回复，通知医助：医生未响应患者的问诊
     */
    void doctor60mNoReply(ConsultCureMqMsg consultCureMqMsg);

    /**
     * 医生1小时未接诊，触发工单
     */
    void doctor60mNotReplyConsult(DoctorAssistantMqMsg doctorAssistantMqMsg);

    /**
     * 医生1小时未接诊，触发工单(健管)
     */
    void doctor60mNotReplyConsultToDa(CureNoReceptionMqMsg cureNoReceptionMqMsg);

    /**
     * 医生接诊超时（48小时未接诊）关闭问诊
     */
    void doctorAcceptTimeout(ConsultCureMqMsg consultCureMqMsg);

    /**
     * 医生接诊超时（48小时未接诊）关闭问诊 【新】
     * 适配蓝绿发布，医生接诊超时mq使用新的topic
     */
    void doctorAcceptTimeoutNew(ConsultCureMqMsg consultCureMqMsg);

    /**
     * 医生47小时内未接诊
     */
    void doctorNotAcceptAfter47h(ConsultCureMqMsg consultCureMqMsg);

    /**
     * 处理患者1小时未支付
     */
    void patient1hNoPaid(ConsultCureMqMsg consultCureMqMsg);

    /**
     * 处理患者24小时未支付，自动取消问诊
     */
    void patient24hNoPaid(ConsultCureMqMsg consultCureMqMsg);

    /**
     * 患者24小时未评价问诊
     */
    void patient24HourNotEvaluateConsult(CommonMqMsg msg);

    /**
     * 提醒延时消息
     */
    void remindDelayMsg(ConsultRemindMqMsg msg);

    /**
     * 处理24小时未支付服务包的订单
     */
    void servicePack24hNoPaid(ServicePackMqMsg msg);

    /**
     * 服务30天增加服务剩余次数
     */
    void servicePack30daysReset(ServicePackMqMsg msg);

    /**
     * 检测服务包过期情况
     */
    void servicePackExpired(ServicePackMqMsg msg);


    void payCallbackBind(ConsultNotifyPayMsg msg);

    void patientLoginMedicalGuide(LoginMedicalGuideMqMsg msg);

    void noReceptionCheck(CureNoReceptionMqMsg msg);

    /**
     * 复诊预约单核销
     **/
    void cancelReserve(ConsultCureWriteOffMqMsg msg);

    /**
     * 发送bd乐桃日程
     **/
    void sendLeTaoTaskRemote(LeTaoTaskRemoteMqMsg msg);

    void supplementMedicalRecord(SupplementMedicalRecordCreateMqMsg msg);

    void effectiveScanCode(EffectiveScanCodeCreateCheckMqMsg msg);

    void checkPatientDiseaseAndCreateEffectiveScanCode(ScanCheckPatientDiseaseMqMsg msg);

    void sendSendOfficialAccountMessage(SendOfficialAccountListMqMsg msg);

    void sendUnconfirmedAppointmentSms(SendCureSmsMqSms msg);

    void syncConsultTimes(ReduceConsultTimesMqMsg reduceConsultTimesMqMsg);

    void autoConfirmFollowupDate(AutoConfirmFollowupDateMsg msg);

    void triggerDoctorPhoneConsultTimer(DoctorPhoneConsultTimerMsg msg);

    void consultReservationRemind(ConsultReservationInfoMqMsg msg);
}
