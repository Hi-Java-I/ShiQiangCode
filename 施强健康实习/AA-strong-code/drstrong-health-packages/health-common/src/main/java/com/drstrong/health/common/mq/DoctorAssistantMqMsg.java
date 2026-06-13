package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.support.IMqMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 医助工单消息实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorAssistantMqMsg extends BaseMessage {

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 业务id
     */
    private String businessId;

    /**
     * 事件id
     */
    private String eventId;

    /**
     * 医患群组id
     */
    private String doctorPatientGroupId;

    /**
     * 患者的医助私聊群组id
     */
    private String assistantPatientGroupId;

    /**
     * 过期条件id
     */
    private String expireId;

    /**
     * 备用字段
     */
    private String alternateField;


    /**
     * 计划Id
     */
    private Long planId;

    @Override
    public String getSerialNumber() {
        return this.businessId + "";
    }
}
