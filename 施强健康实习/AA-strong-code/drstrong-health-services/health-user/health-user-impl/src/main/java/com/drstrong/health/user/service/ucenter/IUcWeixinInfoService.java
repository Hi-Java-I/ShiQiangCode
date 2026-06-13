package com.drstrong.health.user.service.ucenter;

import com.drstrong.health.user.entity.UcWeixinInfoEntity;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 用户微信信息 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-03
 */
public interface IUcWeixinInfoService extends IService<UcWeixinInfoEntity> {

    /**
     * 清空用户微信信息数据
     */
    void realDelAll();

    /**
     * 通过用户中心的用户id和微信unionid查询微信信息
     * @param userId
     * @param unionid
     * @return
     */
    UcWeixinInfoEntity getWeixinInfoByUserIdAndUnionId(Long userId, String unionid);

    Integer updateBindWeChatNoticeFlag(Long ucUserId, Integer noticeFlag);

    Boolean getBindWeChatNoticeFlag(Long ucUserId);
}
