package com.drstrong.health.im.domain.entity;

import lombok.Data;

/**
 * <p>
 * 用户与角色对应关系
 * </p>
 *
 * @author xushaohua
 * @since 2021-10-15
 */
@Data
public class UcUserRole {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 是否注册环信
     */
    private Integer flag;

}
