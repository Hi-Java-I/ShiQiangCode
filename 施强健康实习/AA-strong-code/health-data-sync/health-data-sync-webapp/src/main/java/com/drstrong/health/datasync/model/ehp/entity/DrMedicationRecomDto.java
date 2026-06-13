package com.drstrong.health.datasync.model.ehp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2024/11/19 12:03
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class DrMedicationRecomDto implements Serializable {
    private static final long serialVersionUID = 8531731613275984697L;

    private Long recommendId;

    private Long ucDoctorId;

    private Long ucPatientId;

    private Long doctorId;

    private Long patientId;

    private Integer recomType;

    private String businessId;

    private Integer businessType;

    private Date createdAt;

    private String serialNumber;
}
