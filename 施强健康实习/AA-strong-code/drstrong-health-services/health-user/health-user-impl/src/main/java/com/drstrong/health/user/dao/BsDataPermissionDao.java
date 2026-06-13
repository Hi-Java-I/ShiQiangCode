package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.BsDataPermissionEntity;
import io.lettuce.core.dynamic.annotation.Param;

/**
 * <p>
 * 销售端数据权限表 Dao 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-04
 */
public interface BsDataPermissionDao extends BaseMapper<BsDataPermissionEntity> {

    BsDataPermissionEntity selectByErpId(@Param("erpId") String erpId);

    BsDataPermissionEntity selectByErpIdAndRoleId(@Param("erpId") String erpId, @Param("roleId") Integer roleId);

    Integer removeById(Long id);
}
