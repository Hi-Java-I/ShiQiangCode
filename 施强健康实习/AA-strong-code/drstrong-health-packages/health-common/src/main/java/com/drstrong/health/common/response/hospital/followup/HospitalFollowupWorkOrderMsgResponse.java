package com.drstrong.health.common.response.hospital.followup;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName HospitalFollowupWorkOrderMsgResponse
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/25 11:09
 */
@Data
public class HospitalFollowupWorkOrderMsgResponse implements Serializable {
    private static final long serialVersionUID = 202506251110523523L;

    private Long ucPatientId;
    private Long ucDoctorId;
    private Long id;
    private Long patientPlanId;
    private Long followupPlanId;
    private Long patientInpInfoId;
    private Integer followupSequence;
    private Long orgId;
}
