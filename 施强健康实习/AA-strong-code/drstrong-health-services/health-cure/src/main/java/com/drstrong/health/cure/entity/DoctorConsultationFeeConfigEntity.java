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

/**
 * 医生诊疗费配置表
 *
 * @author liuqiuyi
 */
@Builder
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("doctor_consultation_fee_config")
public class DoctorConsultationFeeConfigEntity implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 用户中心的医生用户ID
     */
    private Long ucDoctorId;
    /**
     * 用户中心的患者用户ID，为0时表示默认诊疗费
     */
    private Long ucPatientId;
    /**
     * 收费金额（单位分）
     */
    private Long charge;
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