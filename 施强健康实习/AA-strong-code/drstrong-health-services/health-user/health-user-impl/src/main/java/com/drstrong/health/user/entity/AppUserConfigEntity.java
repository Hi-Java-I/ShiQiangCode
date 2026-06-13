package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * APP用户个性化配置表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("app_user_config")
public class AppUserConfigEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 应用终端CODE
     */
    private String appTerminalCode;

    /**
     * 应用CODE
     */
    private String appBaseCode;

    /**
     * 应用用户类型
     */
    private Integer appUserRole;

    /**
     * 应用用户id
     */
    private Long appUserId;

    /**
     * 应用排序
     */
    private Integer appSort;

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
