package com.drstrong.health.uaa.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 医生助手信息表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DaDoctorAssistant implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户中心的用户id
     */
    private Long ucUserId;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * ERP ID
     */
    private String erpId;

    /**
     * 部门id
     */
    private Long departmentId;

    /**
     * 部门名称
     */
    private String departmentName;

    /**
     * 公司Id
     */
    private Long companyId;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 职位Id
     */
    private Long jobId;

    /**
     * 职位名称
     */
    private String jobName;

    /**
     * 账户状态0:正常，1:停用
     */
    private Integer accountStatus;

    /**
     * 坐班状态0:坐班中，1:休息
     */
    private Integer shiftStatus;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(value = "changed_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;


}
