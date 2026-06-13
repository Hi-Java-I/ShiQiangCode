package com.drstrong.health.uaa.mapper;

import com.drstrong.health.uaa.domain.UcUserRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

/**
 * <p>
 * 用户与角色对应关系 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-30
 */
public interface UcUserRoleMapper extends BaseMapper<UcUserRole> {
    Integer exists(@Param("ucUserId") Long ucUserId, @Param("roleId") Long roleId);
}
