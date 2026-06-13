package com.drstrong.health.assistant.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName FollowupTaskEventJobDTO
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/22 17:20
 */
@Data
public class FollowupTaskEventJobDTO implements Serializable {
    private static final long serialVersionUID = 202510221724523523L;

    private String param;

    private List<Long> ucDoctorIds;
}
