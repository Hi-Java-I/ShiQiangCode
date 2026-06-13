package com.drstrong.health.uaa.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.uaa.domain.UcUserRole;

/**
 * <p>
 * 用户与角色对应关系 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-30
 */
public interface IUcUserRoleService extends IService<UcUserRole> {
    Boolean exists(Long ucUserId, Long roleId);

    void bindRole(Long ucUserId, Long roleId);
}
