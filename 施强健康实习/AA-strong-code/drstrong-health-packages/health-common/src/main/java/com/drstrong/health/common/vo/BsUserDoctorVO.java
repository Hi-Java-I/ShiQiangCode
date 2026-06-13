package com.drstrong.health.common.vo;

import lombok.Data;

import java.util.Date;

@Data
public class BsUserDoctorVO {

    private Long id;

    /**
     * 医药代表ID
     */
    private Long businessId;


    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 状态0:正常，1:禁用，2删除
     */
    private Integer udStatus;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;
}
