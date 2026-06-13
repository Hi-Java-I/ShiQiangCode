package com.naiterui.ehp.bs.doctor.service;

public interface IAuditMsgService {
    /**
     *医生审核成功后话术发送
     * @param usUserId
     */
    void sendAuditMsg(String msgId,String groupId,String doctorName,Long usUserId,Long doctorId);
}
