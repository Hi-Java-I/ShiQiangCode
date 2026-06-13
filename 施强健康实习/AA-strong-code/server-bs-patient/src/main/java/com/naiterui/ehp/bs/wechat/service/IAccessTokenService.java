package com.naiterui.ehp.bs.wechat.service;

/**
 * @author zhoupeipei
 * @date 2019-06-14 15:20
 * @since 1.0.0
 */
public interface IAccessTokenService {
    /**
     * 获取公众号accesstoken
     * <p>优先读取缓存内token，缓存不存在时，重新刷新。</p>
     * <p>为避免并发刷新，刷新逻辑会排重，返回有可能为null</p>
     * @param appId
     * @param secret
     *
     * @return
     */
    String accessToken();

    /**
     * 根据机构id获取公众号accesstoken
     * <p>优先读取缓存内token，缓存不存在时，重新刷新。</p>
     * <p>为避免并发刷新，刷新逻辑会排重，返回有可能为null</p>
     */
    String accessTokenSaaS(Integer agencyId);

    String accessTokenSaaS(String appId, String appSecret);

}
