package com.drstrong.health.im.domain.entity;

import lombok.Data;

import java.util.Date;

/**
 * <p>
 * 计划表
 * </p>
 *
 * @author xushaohua
 * @since 2021-10-11
 */
@Data
public class DrPlan {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    private Long id;

    /**
     * 姓名
     */
    private String name;

    /**
     * 问卷ID
     */
    private Long surveyId;

    /**
     * 类型1:问诊结束，2:药品签收
     */
    private Integer type;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否有效
     */
    private Boolean available;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 锁
     */
    private Integer version;


}
