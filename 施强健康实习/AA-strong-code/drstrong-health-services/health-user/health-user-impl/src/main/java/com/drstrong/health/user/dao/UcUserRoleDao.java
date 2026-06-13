package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.UcUserRoleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户与角色对应关系 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-31
 */
@Mapper
public interface UcUserRoleDao extends BaseMapper<UcUserRoleEntity> {

    void deleteUcUserRole();

    void saveUcUserRole();

    void initUcUserRoleAfterClearData();

    List<Long> selectUcUserIdByRoleId(@Param("roleId") Long roleId);
}
