package com.naiterui.ehp.bs.doctor.remote.pro;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.model.request.GenerateMiniQrCodeRequest;
import com.drstrong.health.message.remote.api.weChat.WeChatServiceApi;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/11/13
 */
@Component
@Slf4j
public class MessageRemoteApiPlus {

    @Resource
    private WeChatServiceApi weChatServiceApi;

    public String generateMiniQrCode(@RequestBody GenerateMiniQrCodeRequest generateMiniQrCodeRequest) {
        try {
            Result<String> result = weChatServiceApi.generateMiniQrCode(generateMiniQrCodeRequest);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                throw new BusinessException(ExceptionCodes.FAILED);
            }
        } catch (Exception e) {
            log.error("远程调用消息服务 生成小程序二维码失败,generateMiniQrCodeRequest:{}, e:{}", generateMiniQrCodeRequest, e);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
    }
}
