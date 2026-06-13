package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.UcRoleEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 角色 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-31
 */
@Mapper
public interface UcRoleDao extends BaseMapper<UcRoleEntity> {
    UcRoleEntity selectByUserId(Long userId);
}
