package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 权限管理
 * @author gujiadi@cnstrong.cn
 * @date 2021/11/2
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("uc_permission")
public class UcPermissionEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 父权限ID，一级权限为0
     */
    private Long parentId;

    /**
     * 权限名称
     */
    private String permissionName;

    /**
     * url
     */
    private String url;


    /**
     * 授权(多个用逗号分隔，如：user:list,user:create)
     */
    private String perms;

    /**
     * 类型 1：菜单   2：按钮
     */
    private Integer permissionType;

    /**
     * 是否禁用 0:否  1:是
     */
    private Integer disabled;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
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
