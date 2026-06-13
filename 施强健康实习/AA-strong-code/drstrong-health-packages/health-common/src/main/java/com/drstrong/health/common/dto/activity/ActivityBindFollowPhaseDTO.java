package com.drstrong.health.common.dto.activity;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ActivityBindFollowPhaseDTO
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/23 11:35
 */
@Data
public class ActivityBindFollowPhaseDTO implements Serializable {
    private static final long serialVersionUID = 202504231135523523L;

    private Long doctorId;

    private Long patientId;

    private String projectCode;
}
