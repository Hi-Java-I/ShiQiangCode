package com.naiterui.ehp.bs.wechat.service;

import com.naiterui.ehp.bs.wechat.protocol.result.UserInfo;

/**
 * @author zhoupeipei
 * @date 2019-07-01 11:46
 * @since 1.0.0
 */
public interface IWeChatUserService {
    /**
     * 获取用户微信信息
     * @param openId
     *
     * @return
     */
    UserInfo userInfo(Integer agencyId, String openId);
}
