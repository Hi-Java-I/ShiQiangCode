package com.drstrong.health.message.service.weChat;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/24
 */
public interface IAccessTokenService {
    /**
     * 获取小程序accessToken
     * <p>优先读取缓存内token，缓存不存在时，重新刷新。</p>
     * <p>为避免并发刷新，刷新逻辑会排重，返回有可能为null</p>
     *
     * @return
     */
    String accessToken();

    String refreshAccessToken();

    String getToken();

}
