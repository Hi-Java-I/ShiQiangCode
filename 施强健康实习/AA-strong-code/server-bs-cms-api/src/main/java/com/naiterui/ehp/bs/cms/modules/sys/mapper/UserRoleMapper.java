package com.naiterui.ehp.bs.cms.modules.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.modules.sys.entity.UserRole;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户与角色对应关系
 */
public interface UserRoleMapper extends BaseMapper<UserRole> {

    /**
     * 根据用户ID，获取角色ID列表
     */
    @Transactional(readOnly = true)
    List<Long> queryRoleIdList(@Param("userId") Long userId);

    /**
     * 根据角色ID数组，批量删除
     */
    int deleteBatch(Long[] roleIds);
}
