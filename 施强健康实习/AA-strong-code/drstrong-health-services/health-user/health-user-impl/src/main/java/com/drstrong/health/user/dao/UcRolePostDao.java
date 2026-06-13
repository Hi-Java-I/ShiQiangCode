package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.UcRolePostEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 岗位与角色对应关系 Mapper 接口
 * @author gujiadi@cnstrong.cn
 * @date 2021/11/2
 */
@Mapper
public interface UcRolePostDao extends BaseMapper<UcRolePostEntity> {

    Long getRoleId(Long postId);

}
