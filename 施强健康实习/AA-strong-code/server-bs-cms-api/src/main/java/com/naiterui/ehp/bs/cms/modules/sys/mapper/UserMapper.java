package com.naiterui.ehp.bs.cms.modules.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import org.springframework.transaction.annotation.Transactional;

/**
 * 系统用户
 */
public interface UserMapper extends BaseMapper<User> {

    /**
     * 查询用户的所有权限
     *
     * @param userId 用户ID
     */
    @Transactional(readOnly = true)
    List<String> queryAllPerms(@Param("userId") Long userId);

    /**
     * 查询用户的所有菜单ID
     */
    @Transactional(readOnly = true)
    List<Long> queryAllMenuId(@Param("userId") Long userId);

    @Transactional(readOnly = true)
    User findByUsername(@Param("username") String username);

    @Transactional(readOnly = true)
    User getById(@Param("userId") Long userId);

    @Transactional(readOnly = true)
    String getNameById(@Param("userId") Long userId);
}
