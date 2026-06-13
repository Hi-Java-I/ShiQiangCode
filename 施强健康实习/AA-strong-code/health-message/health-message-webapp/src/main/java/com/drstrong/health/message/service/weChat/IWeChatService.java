package com.drstrong.health.message.service.weChat;

import com.drstrong.health.message.model.request.GenerateMiniQrCodeRequest;

import java.util.Map;

/**
 * 微信服务类
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
public interface IWeChatService {

    /**
     * 发送订阅消息
     */
    void sendSubscribeMessage(String openId, String templateId, String page, Map<String, Object> data, Map<String, String> customColor);

    String generateMiniQrCode(GenerateMiniQrCodeRequest generateMiniQrCodeRequest);

}
