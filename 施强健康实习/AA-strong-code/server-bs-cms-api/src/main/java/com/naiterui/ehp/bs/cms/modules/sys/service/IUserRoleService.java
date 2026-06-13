package com.naiterui.ehp.bs.cms.modules.sys.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.modules.sys.entity.UserRole;

/**
 * 用户与角色对应关系
 */
public interface IUserRoleService extends IService<UserRole> {

    void saveOrUpdate(Long userId, List<Long> roleIdList);

    /**
     * 根据角色ID数组，批量删除
     */
    void deleteBatch(Long[] roleIds);

    List<Long> queryRoleIdList(Long id);
}
