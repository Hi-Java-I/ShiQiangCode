package com.drstrong.health.user.dto.request;

import lombok.Data;

import java.util.List;

/**
 * @Author zhangziyan
 * @Create 2024/8/13 20:56
 */
@Data
public class RemarkRemoteRequest {

    private Long ucDoctorId;

    private Long ucPatientId;

    // 就诊人ID
    private Long patientProfileId;

    private List<Long> patientUcUserIds;
}
