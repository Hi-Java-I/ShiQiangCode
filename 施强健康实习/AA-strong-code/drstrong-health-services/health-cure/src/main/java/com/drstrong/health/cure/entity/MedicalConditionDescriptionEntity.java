package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * <p>
 * 病情描述
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-10-31
 */
@Builder
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("medical_condition_description")
public class MedicalConditionDescriptionEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 医生账户中心Id,为0表示全局默认
     */
    private Long ucDoctorId;

    /**
     * 患者账户中心Id,为0表示全局默认
     */
    private Long ucPatientId;

    /**
     * 业务类型 1图文咨询
     */
    private Integer businessType;

    /**
     * 业务id（businessType：1 问诊ID）
     */
    private Long businessId;

    /**
     * 检查单ID
     */
    private Long checklistId;

    /**
     * 描述内容
     */
    private String description;

    /**
     * 提交时间
     */
    private Date addTime;

    /**
     * 提醒次数
     */
    private Integer reminderCount;

    /**
     * 提交状态 0：未提交 1已提交
     */
    private Integer addState;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    private Integer delFlag;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

}
