package com.drstrong.health.user.dto.response.activity;

import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @ClassName ActivityProjectDoctorPatientInfoResponse
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/16 16:41
 */
@Data
public class ActivityProjectDoctorPatientInfoResponse {
    /**
     * 组id
     */
    private Long activityGroupId;
    /**
     * 医生名称、患者名称
     */
    private String name;
    /**
     * 页码
     */
    private Integer pageNum = 1;
    /**
     * 页面
     */
    private Integer pageSize = 999;
    /**
     * 不良
     */
    private Integer badFlag;
    /**
     * 状态
     */
    private Integer status;

    /**
     * 诊断组编码
     */
    private String diagnosisGroupCode;

    /**
     * 医生id
     */
    private Long doctorId;
}
