package com.drstrong.health.cure.feign;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @ClassName AiAssistantFeignClient
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/25 14:11
 */
@FeignClient(name = ServiceNameConstants.HEALTH_AI_ASSISTANT)
public interface AiAssistantFeignClient {
    @GetMapping("/chat/call")
    @ApiOperation("聊天-阻塞式")
    String call(@RequestParam(value = "chatId") String chatId,
                @RequestParam(value = "patientUcUserId") Long patientUcUserId,
                @RequestParam(value = "doctorUcUserId") Long doctorUcUserId,
                @RequestParam(value = "userContent") String userContent,
                @RequestParam(value = "bizType") String bizType);

    @PostMapping("/ai-scene/save")
    @ApiOperation("医患AI服务场景保存")
    JSONObject aiSceneSave(@RequestBody AiSceneRequest request);

    @PostMapping("/ai-scene/list")
    @ApiOperation("医患AI服务场景列表")
    JSONObject aiSceneList(@RequestBody AiSceneRequest request);

    @PostMapping("/ai-scene/close")
    @ApiOperation("医患AI服务场景关闭")
    JSONObject aiSceneClose(@RequestBody AiSceneRequest request);
}
