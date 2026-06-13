package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 用户扫码记录表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("uc_scan_record")
public class UcScanRecordEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 受邀者微信openId（小程序）
     */
    private String inviteeOpenId;

    /**
     * 受邀者微信唯一标识
     */
    private String inviteeUnionId;

    /**
     * 来源标记 0 未知 1 解螺旋
     */
    private Integer userSource;

    /**
     * 邀请者ID
     */
    private Long inviterId;

    /**
     * 受邀者用户类型 1 患者 2 医生 3医助
     */
    private Integer inviteeAccountType;

    /**
     * 邀请者用户类型 1 患者 2 医生 3医助
     */
    private Integer inviterAccountType;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    @TableLogic
    private Integer delFlag;

    /**
     * 备注
     */
    private String remarks;
}
