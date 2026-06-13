package com.drstrong.health.user.dto.request.activity;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName ActivityProjectPatientGroupQueryRequest
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/14 18:29
 */
@Data
public class ActivityProjectPatientBatchQueryRequest implements Serializable {
    private static final long serialVersionUID = 202503141829523523L;
    private List<Long> ucPatientId;
    private List<Long> ucDoctorId;
}
