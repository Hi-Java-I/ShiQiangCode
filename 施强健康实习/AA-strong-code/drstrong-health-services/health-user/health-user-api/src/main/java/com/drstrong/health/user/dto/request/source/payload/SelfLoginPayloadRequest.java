package com.drstrong.health.user.dto.request.source.payload;

import lombok.Data;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
@Data
public class SelfLoginPayloadRequest {

    private String groupId;
    private Long ucDoctorId;
    private String jsCode;
}