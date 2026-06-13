package com.drstrong.health.user.vo;

import lombok.Data;

import java.util.List;

/**
 * 权限管理 VO
 * @author gujiadi@cnstrong.cn
 * @date 2021/11/2
 */
@Data
public class UcPermissionVO {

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
     * 是否禁用 0:否  1:是
     */
    private Integer disabled;

    /**
     * 子集
     */
    private List<UcPermissionVO> children;
}
