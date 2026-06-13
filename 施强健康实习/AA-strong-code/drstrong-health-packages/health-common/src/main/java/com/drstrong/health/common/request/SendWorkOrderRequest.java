package com.drstrong.health.common.request;

import lombok.Data;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/7/8 14:13
 */
@Data
public class SendWorkOrderRequest {
    private Long ucPatientId;

    private Long ucDoctorId;

    private Integer dateInterval;
}
