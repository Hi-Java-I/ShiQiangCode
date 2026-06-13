package com.drstrong.health.uaa.mapper;

import com.drstrong.health.uaa.domain.UcRolePermission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
 * <p>
 * 角色与权限对应关系 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-01
 */
public interface UcRolePermissionMapper extends BaseMapper<UcRolePermission> {
    List<String> selectPermsByRoleId(@Param("roleId") Long roleId);

}
