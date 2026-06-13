package com.drstrong.health.im.domain.vo;

import lombok.Data;


@Data
public class AssistantDoctorResponse {

    /**
     * BD用户中心ID
     */
    private Long ucAssistantId;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

}
