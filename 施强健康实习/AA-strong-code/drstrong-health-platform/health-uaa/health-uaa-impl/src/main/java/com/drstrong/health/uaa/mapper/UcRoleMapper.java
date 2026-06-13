package com.drstrong.health.uaa.mapper;

import com.drstrong.health.uaa.domain.UcRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 角色 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-30
 */
public interface UcRoleMapper extends BaseMapper<UcRole> {
    UcRole selectByUserId(Long userId);
}
