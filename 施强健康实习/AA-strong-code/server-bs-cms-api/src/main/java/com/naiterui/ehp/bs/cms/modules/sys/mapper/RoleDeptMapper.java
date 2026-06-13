package com.naiterui.ehp.bs.cms.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.modules.sys.entity.RoleDept;

/**
 * 角色与部门对应关系
 */
public interface RoleDeptMapper extends BaseMapper<RoleDept> {

    /**
     * 根据角色ID数组，批量删除
     */
    int deleteBatch(Long[] roleIds);
}
