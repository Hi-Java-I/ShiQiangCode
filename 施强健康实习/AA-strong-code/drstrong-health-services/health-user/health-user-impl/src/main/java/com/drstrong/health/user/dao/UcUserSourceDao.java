package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.UcUserSourceEntity;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 用户来源表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-11
 */
public interface UcUserSourceDao extends BaseMapper<UcUserSourceEntity> {
    UcUserSourceEntity selectByInviteeIdAndInviteeAccountType(@Param("inviteeId") Long inviteeId, @Param("inviteeAccountType") Integer inviteeAccountType);
}
