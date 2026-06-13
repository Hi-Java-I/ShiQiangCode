package com.drstrong.health.user.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ServiceNameConstants.HEALTH_AI_ASSISTANT)
public interface AiAssistantFeignClient {

    @GetMapping("/chat/call")
    @ApiOperation("聊天-阻塞式")
    String call(@RequestParam(value = "chatId") String chatId,
                @RequestParam(value = "patientUcUserId") Long patientUcUserId,
                @RequestParam(value = "doctorUcUserId") Long doctorUcUserId,
                @RequestParam(value = "userContent") String userContent,
                @RequestParam(value = "bizType") String bizType);

}
