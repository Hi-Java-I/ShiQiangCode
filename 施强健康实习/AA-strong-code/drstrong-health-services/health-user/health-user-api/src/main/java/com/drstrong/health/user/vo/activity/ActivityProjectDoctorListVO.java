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
public class ActivityProjectDoctorListVO {
    /**
     * 医生ucId
     */
    private List<Long> ucDoctorId;
    /**
     * 医生ucId
     */
    private List<Long> bindUcDoctorId;
    /**
     * 是否查询全部
     */
    private Boolean selectAll = Boolean.FALSE;
}
