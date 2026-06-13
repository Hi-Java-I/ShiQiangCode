package com.naiterui.ehp.bs.cms.modules.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Menu;
import org.springframework.transaction.annotation.Transactional;

/**
 * 菜单管理
 */
public interface MenuMapper extends BaseMapper<Menu> {

    /**
     * 根据父菜单，查询子菜单
     *
     * @param parentId 父菜单ID
     */
    @Transactional(readOnly = true)
    List<Menu> queryListParentId(@Param("parentId") Long parentId);

    /**
     * 获取不包含按钮的菜单列表
     */
    @Transactional(readOnly = true)
    List<Menu> queryNotButtonList();

    @Transactional(readOnly = true)
    List<Menu> queryHiddenList(@Param("hidden") Integer hidden);

    @Transactional(readOnly = true)
    List<Menu> getByIds(Long[] ids);

}
