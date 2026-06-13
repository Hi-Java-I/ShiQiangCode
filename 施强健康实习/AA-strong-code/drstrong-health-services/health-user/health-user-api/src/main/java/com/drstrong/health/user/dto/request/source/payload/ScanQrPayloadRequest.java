package com.drstrong.health.user.dto.request.source.payload;

import lombok.Data;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
@Data
public class ScanQrPayloadRequest {

    private Long ucDoctorId;
    private String jsCode;
}