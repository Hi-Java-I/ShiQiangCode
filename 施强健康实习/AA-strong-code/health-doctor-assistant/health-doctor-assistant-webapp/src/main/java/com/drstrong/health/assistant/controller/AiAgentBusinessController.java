package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.constant.AiSceneConstant;
import com.drstrong.health.assistant.service.IAiAgentBusinessService;
import com.drstrong.health.common.enums.ToArtificialTriggerTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.utils.UserUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/aiAgent/business")
@Api(tags = "AI智能体相关业务Controller")
public class AiAgentBusinessController {

    @Resource
    private IAiAgentBusinessService aiAgentService;

    @Resource
    RedisTemplate<String, Object> redisTemplate;

    @PostMapping("/prescriptionWaitBuy/toArtificial")
    @ApiOperation(value = "转人工")
    public Result<Void> toArtificial(@RequestBody AiSceneRequest aiSceneRequest) {
        aiSceneRequest.setPatientUserId(UserUtil.getUserId());
        aiSceneRequest.setToArtificialTriggerType(ToArtificialTriggerTypeEnum.CLICK.getType());
        aiAgentService.toArtificial(aiSceneRequest);
        return Result.success();
    }

    @GetMapping("/openChatSummaryNavigation")
    @ApiOperation(value = "打开导航")
    public Result<Void> openChatSummaryNavigation(@RequestParam("chatSummaryId") String chatSummaryId) {
        redisTemplate.opsForValue().set(String.format(AiSceneConstant.PRE_WAIT_BUY_WORK_ORDER_CHAT_SUMMARY_NAVIGATION, chatSummaryId), 1,1, TimeUnit.HOURS);
        return Result.success();
    }

}
