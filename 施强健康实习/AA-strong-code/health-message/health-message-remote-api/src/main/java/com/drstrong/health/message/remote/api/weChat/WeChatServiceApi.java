package com.drstrong.health.message.remote.api.weChat;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.model.request.GenerateMiniQrCodeRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author lx
 * @date 2023/2/6 14:39
 */
@FeignClient(name = "health-message", path = "/weChat")
public interface WeChatServiceApi {

    /**
     * 生成小程序二维码
     */
    @PostMapping("/generate/mini/qrCode")
    Result<String> generateMiniQrCode(@RequestBody GenerateMiniQrCodeRequest generateMiniQrCodeRequest);

}
