package com.drstrong.health.assistant.model.request.smsTemplate;

import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/10/14 9:52
 */
@Data
public class PatientTwoTemplateReq {
    private Long doctorUcId;
    private Long hospitalId;
    private String mid;
}
