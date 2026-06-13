package com.drstrong.health.third.party.model.followup.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName HospitalFollowupWorkOrderRequest
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 12:03
 */
@Data
public class HospitalFollowupWorkOrderResponse implements Serializable {

    private Long ucPatientId;

    private Long ucDoctorId;

    private Long id;

    private Long patientPlanId;

    private Long followupPlanId;

    private Long patientInpInfoId;

    private Integer followupSequence;

    private Integer followupStatus;

    private Long orgId;
}
