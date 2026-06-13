package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author liuqiuyi
 * @date 2025/10/29 14:01
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName("consult_fee_config")
public class ConsultFeeConfigEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 医生账户中心Id,为0表示全局默认
     */
    @TableField("uc_doctor_id")
    private Long ucDoctorId;

    /**
     * 患者账户中心Id,为0表示全局默认
     */
    @TableField("uc_patient_id")
    private Long ucPatientId;

    /**
     * 服务类型：0-图文问诊，2-电话问诊
     */
    @TableField("service_type")
    private Integer serviceType;


    /**
     * 收费金额（单位分）
     */
    @TableField("charge")
    private Long charge;

    /**
     * 问诊对话次数(-1表示无限次)
     */
    @TableField("times")
    private Long times;

    /**
     * 问诊时长,以分为单位
     */
    @TableField("duration")
    private Long duration;

    /**
     * 状态(0-未启用,1-启用)
     */
    @TableField("config_status")
    private Integer configStatus;

    /**
     * 版本号
     */
    @TableField("version")
    private Integer version;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    @TableField("del_flag")
    @TableLogic
    private Integer delFlag;

    /**
     * 创建人
     */
    @TableField("created_by")
    private Long createdBy;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    @TableField("changed_by")
    private Long changedBy;

    /**
     * 修改时间
     */
    @TableField("changed_at")
    private LocalDateTime changedAt;
}
