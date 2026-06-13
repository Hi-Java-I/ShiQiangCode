package com.naiterui.ehp.bs.patient.service.message;

import com.naiterui.ehp.bp.bo.patient.MsgPublishBO;
import com.naiterui.ehp.bp.bo.patient.MsgPublishParamBO;
import com.naiterui.ehp.bp.bo.patient.RequireReplyTemplateMsgBO;
import com.naiterui.ehp.bs.patient.bo.notice.BaseNotice;
import com.naiterui.ehp.bs.patient.vo.message.MessageVo;
import com.naiterui.ehp.bs.patient.vo.message.OfflineTemplateMessage;

/**
 * @Date:2018/11/1
 * @Time:10:16
 * @Version:V1.0
 */
public interface IMessageSendService {

    Integer sendMessage(MessageVo messageVo);


    Integer sendOfflineMessage(OfflineTemplateMessage offlineTemplateMessage);

    MsgPublishBO publishMessage(MsgPublishParamBO publishParamBO);

    /**
     * 提醒患者认证
     */
    MsgPublishBO publishAuditMessage(Long patientId);

    /**
     * 向患者发送支付问诊费消息
     * @param patientId
     * @param doctorId
     * @param doctorName
     */
    void sendPatientNeedPayMsg(Long patientId, Long doctorId,String doctorName,Integer consultPrice);
    /**
     * 向患者发送填写病历请求
     * @param patientId
     * @param doctorId
     * @param doctorName
     */
    void sendPatientSendCondition(Long patientId,Long doctorId,String doctorName);


    void sendReserve(RequireReplyTemplateMsgBO param);
}
