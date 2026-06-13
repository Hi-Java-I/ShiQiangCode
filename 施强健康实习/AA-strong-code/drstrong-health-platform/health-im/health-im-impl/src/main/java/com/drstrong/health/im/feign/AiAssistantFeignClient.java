package com.drstrong.health.im.feign;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ServiceNameConstants.HEALTH_AI_ASSISTANT)
public interface AiAssistantFeignClient {

    @PostMapping("/ai-scene/save")
    @ApiOperation("医患AI服务场景保存")
    JSONObject aiSceneSave(@RequestBody AiSceneRequest request);

    @PostMapping("/ai-scene/close")
    @ApiOperation("医患AI服务场景关闭")
    JSONObject aiSceneClose(@RequestBody AiSceneRequest request);

    @PostMapping("/ai-scene/list")
    @ApiOperation("医患AI服务场景列表")
    JSONObject aiSceneList(@RequestBody AiSceneRequest request);

    @PostMapping("/ai-scene/inProgressAiScene")
    @ApiOperation("医患AI服务场景置为进行中")
    void inProgressAiScene(@RequestBody AiSceneRequest request);
}
