package com.naiterui.ehp.bs.cms.modules.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Role;
import org.springframework.transaction.annotation.Transactional;

/**
 * 角色管理
 */
public interface RoleMapper extends BaseMapper<Role> {

    @Transactional(readOnly = true)
    Long getDeptIdById(@Param("id") Long id);

    @Transactional(readOnly = true)
    List<Role> getSelect();

}
