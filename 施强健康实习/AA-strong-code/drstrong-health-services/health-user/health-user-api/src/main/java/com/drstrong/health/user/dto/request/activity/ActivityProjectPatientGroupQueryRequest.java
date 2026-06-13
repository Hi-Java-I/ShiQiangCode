package com.drstrong.health.user.dto.request.activity;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName ActivityProjectPatientGroupQueryRequest
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/14 18:29
 */
@Accessors(chain = true)
@Data
public class ActivityProjectPatientGroupQueryRequest implements Serializable {
    private static final long serialVersionUID = 202503141829523523L;
    private Long ucPatientId;
    private Long ucDoctorId;
    private String projectCode;
    private Long projectId;
    private List<String> projectCodeList;
}
