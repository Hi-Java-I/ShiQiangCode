package com.naiterui.ehp.bs.cms.modules.sys.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.modules.sys.entity.RoleMenu;

/**
 * 角色与菜单对应关系
 */
public interface IRoleMenuService extends IService<RoleMenu> {

    void saveOrUpdate(Long roleId, List<Long> menuIdList);

    /**
     * 根据角色ID，获取菜单ID列表
     */
    List<Long> queryMenuIdList(Long roleId);

    /**
     * 根据角色ID数组，批量删除
     */
    void deleteBatch(Long[] roleIds);

}
