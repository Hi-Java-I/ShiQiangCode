package com.naiterui.ehp.bs.patient.constants;

import com.naiterui.ehp.bp.constants.CommonConstant;

/**
 * @author zhoupeipei
 * @date 2019-06-12 22:08
 * @since 1.0.0
 */
public class CacheConstant {
    private static final String WECHAT_MESSAGE_LOCK_PRE = CommonConstant.REDIS_PRE_PT + "WECHAT_MEAASGE_LOCK_";

    /**
     * 获取微信回调消息锁缓存key
     * @param sign  <p>普通消息，sign为消息id ：msgid</p>
     *              <p>时间消息为用户openid加请求时间戳 ： openId_42571352</p>
     *
     * @return
     */
    public static String getWechatMessageLockKey(String sign) {
       return WECHAT_MESSAGE_LOCK_PRE + sign;
    }
}
