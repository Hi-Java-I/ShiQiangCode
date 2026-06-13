package com.drstrong.health.datasync.model.ehp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author liuqiuyi
 * @date 2024/11/20 20:23
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class EffectiveScanDto implements Serializable {
    private static final long serialVersionUID = -6670858742350596671L;

    private Long id;
    private Long ucDoctorId;
    private Long ucPatientId;
    private LocalDateTime createdAt;
}
