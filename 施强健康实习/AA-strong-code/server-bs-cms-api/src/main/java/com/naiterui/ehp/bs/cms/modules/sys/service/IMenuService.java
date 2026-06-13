package com.naiterui.ehp.bs.cms.modules.sys.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Menu;

/**
 * 菜单管理
 */
public interface IMenuService extends IService<Menu> {

    List<Menu> queryList();

    /**
     * 获取不包含按钮的菜单列表
     */
    List<Menu> queryNotButtonList();

    List<Menu> queryNotHiddenList();

    /**
     * 获取用户菜单列表
     */
    List<Menu> getUserMenuList(Long userId);

    /**
     * 删除
     */
    void delete(Long menuId) throws BusinessException;

}
