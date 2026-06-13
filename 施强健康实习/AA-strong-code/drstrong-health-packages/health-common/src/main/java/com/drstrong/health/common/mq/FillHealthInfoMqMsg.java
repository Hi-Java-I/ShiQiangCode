package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zzw
 * @date 2022/09/26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FillHealthInfoMqMsg extends BaseMessage {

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

    @Override
    public String getSerialNumber() {
        return String.valueOf(patientId);
    }
}
