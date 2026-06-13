package com.drstrong.health.common.dto.doctorassistant;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName PatientAddRelationDTO
 * @Description
 * @Author xuchenkang
 * @Date 2024/9/3 15:00
 */
@Data
public class PatientAddRelationDTO implements Serializable {
    private static final long serialVersionUID = 202409031500523523L;

    private Long ucPatientId;

    private Long ucDoctorId;

    private Long workOrderId;
}
