package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.UcWeixinOpenidEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

/**
 * <p>
 * 用户微信openId Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-03
 */
public interface UcWeixinOpenidDao extends BaseMapper<UcWeixinOpenidEntity> {
    String selectOpenId(@Param("userId") Long userId, @Param("accountType") Integer accountType, @Param("platformType") Integer platformType);

    String selectUserRealName(@Param("openId") String openId);

    Long selectUserId(@Param("openId") String openId);

    String selectUserNickName(@Param("openId") String openId);

    String selectMobile(@Param("openId") String openId);

    void deleteWeixinOpenid();
}
