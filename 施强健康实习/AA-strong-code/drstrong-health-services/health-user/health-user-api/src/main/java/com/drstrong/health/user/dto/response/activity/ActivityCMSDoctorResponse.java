package com.drstrong.health.user.dto.response.activity;

import lombok.Data;

@Data
public class ActivityCMSDoctorResponse {
    private Long id;

    private Long ucUserId;

    private String name;

    private Integer hospitalId;

    private String hospitalName;

    private String phone;

    private Integer status;
}
