package com.drstrong.health.common.dto;

import lombok.Data;

import java.util.Set;

@Data
public class PatientDoctorsDTO {

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生ids
     */
    private Set<Long> doctorIds;
}
