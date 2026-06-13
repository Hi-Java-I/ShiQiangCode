package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.UcPermissionEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * 权限表 mapper
 * @author gujiadi@cnstrong.cn
 * @date 2021/11/2
 */
@Mapper
public interface UcPermissionDao extends BaseMapper<UcPermissionEntity> {

    List<UcPermissionEntity> getPermission();
}
