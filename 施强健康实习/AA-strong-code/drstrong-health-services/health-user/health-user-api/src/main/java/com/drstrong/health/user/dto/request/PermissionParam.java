package com.drstrong.health.user.dto.request;

import lombok.Data;

import java.util.List;

/**
 * 权限请求入参
 * @author gujiadi@cnstrong.cn
 * @since 2021/11/4
 */
@Data
public class PermissionParam {

    /**
     * 角色ID
     */
    private Integer roleId;

    /**
     * 权限ID集合
     */
    private List<Integer> permissionIdList;
}
