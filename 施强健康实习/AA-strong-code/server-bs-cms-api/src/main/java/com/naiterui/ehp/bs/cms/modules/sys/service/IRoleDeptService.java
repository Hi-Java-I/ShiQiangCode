package com.naiterui.ehp.bs.cms.modules.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.modules.sys.entity.RoleDept;

/**
 * 角色与部门对应关系
 */
public interface IRoleDeptService extends IService<RoleDept> {

    /**
     * 根据角色ID数组，批量删除
     */
    void deleteBatch(Long[] roleIds);
}
