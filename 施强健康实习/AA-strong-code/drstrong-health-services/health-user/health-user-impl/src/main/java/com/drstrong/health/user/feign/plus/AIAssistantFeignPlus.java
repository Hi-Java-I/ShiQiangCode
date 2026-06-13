package com.drstrong.health.user.feign.plus;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.user.feign.AiAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class AIAssistantFeignPlus {

    @Resource
    private AiAssistantFeignClient aiAssistantFeignClient;

    public String call(String chatId, Long patientUcUserId, Long doctorUcUserId, String userContent, String bizType) {
        try {
            log.info("调用AI聊天参数，chatId:{},patientUcUserId:{},doctorUcUserId:{},userContent:{},bizType:{}", chatId, patientUcUserId, doctorUcUserId, userContent, bizType);
            return aiAssistantFeignClient.call(chatId, patientUcUserId, doctorUcUserId, userContent, bizType);
        } catch (Exception e) {
            log.error("调用AI聊天失败", e);
        }
        return StrUtil.EMPTY;
    }
}
