package com.drstrong.health.common.request.patient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2025/7/8 20:58
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientDiseaseCountRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long ucDoctorId;
    private Long ucPatientId;
    private Date createTimeStart;
    private Date createTimeEnd;
}
