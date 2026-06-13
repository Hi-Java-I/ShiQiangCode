package com.naiterui.ehp.bs.wechat.service;

/**
 * @author zhoupeipei
 * @date 2019-06-28 10:49
 * @since 1.0.0
 */
public interface IWeChatService {
    String checkToken(String signature, String timestamp, String nonce, String echostr, Integer agencyId);
}
