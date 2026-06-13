package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @since 2023/8/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendReminderTemplateMqMsg extends BaseMessage {

    private static final long serialVersionUID = -6219631983615099194L;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

}
