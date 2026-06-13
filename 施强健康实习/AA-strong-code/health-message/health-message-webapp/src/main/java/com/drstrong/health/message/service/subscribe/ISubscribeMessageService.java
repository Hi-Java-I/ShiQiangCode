package com.drstrong.health.message.service.subscribe;


/**
 * 微信订阅消息服务类
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
public interface ISubscribeMessageService {

    /**
     * 处理订阅消息推送
     *
     * @param arr
     */
    void startProcessSubscribeMessage(String[] arr);
}
