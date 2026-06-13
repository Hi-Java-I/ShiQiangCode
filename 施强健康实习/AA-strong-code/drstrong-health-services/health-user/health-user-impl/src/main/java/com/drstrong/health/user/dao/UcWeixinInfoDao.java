package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.UcWeixinInfoEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

/**
 * <p>
 * 用户微信信息 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-03
 */
public interface UcWeixinInfoDao extends BaseMapper<UcWeixinInfoEntity> {

    void deleteWeixinInfo();

    Integer updateBindWeChatNoticeFlag(@Param("ucUserId") Long ucUserId, @Param("noticeFlag") Integer noticeFlag);

    UcWeixinInfoEntity selectByUcUserId(@Param("ucUserId") Long ucUserId);
}
