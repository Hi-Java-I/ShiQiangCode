package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @since 2022/10/10
 * 待接诊工单创建事件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DaFollowCreateEventMqMsg extends BaseMessage {

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 医患群组id
     */
    private String doctorPatientGroupId;

    /**
     * 患者的医助私聊群组id
     */
    private String assistantPatientGroupId;

}
