package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 患者账号类型拓展信息
 * </p>
 *
 * @author xushaohua
 * @since 2023-1-9
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("uc_patient_account_type_info")
@Accessors(chain = true)
public class UcPatientAccountTypeInfoEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户中心id
     */
    private Long ucUserId;

    /**
     * 患者： 0-微信  1-支付宝
     */
    private Integer accountType;

    /**
     * 平台唯一标识：支付宝-userId  微信-unionId
     */
    private String platformId;

    /**
     * 创建时间
     */
    // @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    // @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    @TableLogic
    private Integer delFlag;

}
