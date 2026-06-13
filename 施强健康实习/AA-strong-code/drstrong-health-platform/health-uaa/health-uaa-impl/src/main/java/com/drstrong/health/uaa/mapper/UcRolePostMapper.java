package com.drstrong.health.uaa.mapper;

import com.drstrong.health.uaa.domain.UcRolePost;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

/**
 * <p>
 * 岗位与角色对应关系 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-02
 */
public interface UcRolePostMapper extends BaseMapper<UcRolePost> {
    Long selectRoleIdByPostId(@Param("postId") Long postId);
}
