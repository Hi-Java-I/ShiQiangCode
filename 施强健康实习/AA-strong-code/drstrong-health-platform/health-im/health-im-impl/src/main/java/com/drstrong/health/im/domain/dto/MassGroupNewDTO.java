package com.drstrong.health.im.domain.dto;

import lombok.Data;

/**
 * @author liping
 * @since 2022/8/26
 */
@Data
public class MassGroupNewDTO {

    private String groupId;

    private String doctorName;

    private String patientName;

    private Long ucDoctorId;

    private Long ucPatientId;

}
