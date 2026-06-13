package com.drstrong.health.user.vo.activity;

import lombok.Data;

import java.util.List;

/**
 * @ClassName ActivityProjectPatientInfoVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/15 19:20
 */
@Data
public class ActivityProjectDoctorPatientInfoVO {
    /**
     * 医生ucId
     */
    private Long ucDoctorId;
    /**
     * 医生名称
     */
    private String doctorName;
    /**
     * 医生名称
     */
    private List<ActivityProjectPatientInfoVO> patients;
}
