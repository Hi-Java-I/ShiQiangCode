package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.UcRolePermissionEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 角色与权限对应关系 Mapper 接口
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/11/3
 */
@Mapper
public interface UcRolePermissionDao extends BaseMapper<UcRolePermissionEntity> {


    List<Long> getPermissionId(Long roleId);

    void save(Integer roleId, List<Integer> permissionIdList);

    void deleteByRoleId(Integer roleId);
}
