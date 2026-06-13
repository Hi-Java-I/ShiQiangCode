package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p> 包含JPA相关注解的entity
 * 医生资费全局设置表
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-07-17
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("dr_consult_charge_global")
@ApiModel(value = "DrConsultChargeGlobal对象", description = "医生资费全局设置表")
public class DrConsultChargeGlobal implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("医生ID")
    @TableField("doctor_id")
    private Long doctorId;

    @ApiModelProperty("用户中心的医生用户ID")
    @TableField("uc_doctor_id")
    private Long ucDoctorId;

    @ApiModelProperty("门诊患者首次免费开关 1:打开 0:关闭")
    @TableField("firs_cure_free")
    private Integer firsCureFree;

    @ApiModelProperty("医生发起问诊默认免费开关 1:打开 0:关闭")
    @TableField("doctor_add_cure_free")
    private Integer doctorAddCureFree;

    @ApiModelProperty("是否删除")
    @TableField("del_flag")
    private Boolean delFlag;

    @ApiModelProperty("创建人")
    @TableField("created_by")
    private Long createdBy;

    @ApiModelProperty("创建日期")
    @TableField("created_at")
    private LocalDateTime createdAt;

    @ApiModelProperty("修改人")
    @TableField("changed_by")
    private Long changedBy;

    @ApiModelProperty("修改日期")
    @TableField("changed_at")
    private LocalDateTime changedAt;

    @TableField("version")
    private Integer version;


}
