package com.naiterui.ehp.bs.cms.modules.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.modules.sys.entity.RoleMenu;
import org.springframework.transaction.annotation.Transactional;

/**
 * 角色与菜单对应关系
 */
public interface RoleMenuMapper extends BaseMapper<RoleMenu> {

    /**
     * 根据角色ID，获取菜单ID列表
     */
    @Transactional(readOnly = true)
    List<Long> queryMenuIdList(@Param("roleId") Long roleId);

    /**
     * 根据角色ID数组，批量删除
     */
    int deleteBatch(Long[] roleIds);
}
