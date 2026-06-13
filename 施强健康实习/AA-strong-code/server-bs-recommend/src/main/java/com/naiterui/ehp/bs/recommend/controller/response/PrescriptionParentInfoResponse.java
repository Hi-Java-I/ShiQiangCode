package com.naiterui.ehp.bs.recommend.controller.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author chuangyin
 * @date 2025/11/29 18:00
 * @description 返回类
 */
@Data
public class PrescriptionParentInfoResponse {
    private String parentSn;
    private String prescriptionSn;
    private String instanceSn;
    private LocalDateTime instanceCreatedAt;
    private LocalDateTime pirCreatedAt;
}
