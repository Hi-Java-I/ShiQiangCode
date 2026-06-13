package com.drstrong.health.datasync.model.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2025/6/24 12:13
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientDataRepairRequest implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    private Set<Long> ucPatientIds;
    private Set<Long> ucDoctorIds;

    private Long startId;

    private Long endId;
}
