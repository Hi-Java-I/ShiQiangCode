package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zzw
 * @date 2022/12/27
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BuildRecordMqMsg extends BaseMessage {

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * bd用户中心id
     */
    private Long bdUserId;

    /**
     * 患者名称
     */
    private String patientName;

    /**
     * 医生名称
     */
    private String doctorName;

    /**
     * bd名称
     */
    private String bdName;

    /**
     * 群id
     */
    private String groupId;

    /**
     * 私聊群id
     */
    private String privateGroupId;

    /**
     * 患者头像
     */
    private String patientHeadUrl;

    /**
     * eprID
     */
    private String erpId;

    /**
     * bd用户中心id
     */
    private Long bdUcId;


    @Override
    public String getSerialNumber() {
        return String.valueOf(patientId);
    }
}
