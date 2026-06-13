package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author chuangyin
 * @date 2025/12/23 11:22
 * @description ai投诉推送企微类
 */
@Data
@TableName("ai_complaint_push")
public class AiComplaintPushEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 患者ucUserId */
    @TableField("patient_user_id")
    private Long patientUserId;

    /** 医生ucUserId */
    @TableField("doctor_user_id")
    private Long doctorUserId;

    /** 工单id（long） */
    @TableField("work_order_id")
    private Long workOrderId;

    /** 推送状态（0-待推送 1-已推送 2-推送失败） */
    @TableField("push_status")
    private Integer pushStatus;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 创建人 */
    @TableField("created_by")
    private Long createdBy;

    /** 更新时间 */
    @TableField("changed_at")
    private LocalDateTime changedAt;

    /** 更新人 */
    @TableField("changed_by")
    private Long changedBy;

    /** 删除标记：1-已删除 0-未删除 */
    @TableField("del_flag")
    private Integer delFlag;
}