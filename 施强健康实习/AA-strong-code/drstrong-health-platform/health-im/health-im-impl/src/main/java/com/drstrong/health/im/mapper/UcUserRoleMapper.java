package com.drstrong.health.im.mapper;

import com.drstrong.health.im.domain.entity.UcUserRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 * 用户与角色对应关系 Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2021-10-15
 */
public interface UcUserRoleMapper extends BaseMapper<UcUserRole> {

    List<Long> getCommonIds();

    List<Long> getRepairUserId();
}
