package com.drstrong.health.imapi.domain.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/3/15 14:37
 */
@Data
public class PatientDoctorGroupIdDTO implements Serializable {

    /**
     * 医生id
     */
    private Long ucDoctorId;

    /**
     * 患者id
     */
    private Long ucPatientId;

    /**
     * 三方群聊id
     */
    private String groupId;

    /**
     * 患者私聊群id
     */
    private String privateGroupId;
}
