package com.naiterui.ehp.bs.recommend.controller.ai;

import com.drstrong.health.common.im.PrescriptionWaitBuyAiAgentMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.recommend.dto.ActivityDTO;
import com.naiterui.ehp.bs.recommend.dto.ai.AiAgentTestCardDTO;
import com.naiterui.ehp.bs.recommend.service.ai.AIAgentService;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @ClassName AiAgentController
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/20 10:26
 */
@RestController
@RequestMapping("/prescription/ai/agent")
public class AiAgentController {

    @Resource
    private AIAgentService aiAgentService;

    @ApiOperation(value = "获取ai卡片消息")
    @PostMapping("/sendAiCardTest")
    public CommonResponse<Void> sendAiCardTest(@RequestBody AiAgentTestCardDTO aiAgentTestCardDTO) {
        aiAgentService.sendAiCardTest(aiAgentTestCardDTO);
        return CommonResponse.success();
    }

    @ApiOperation(value = "ai调用发放消息")
    @PostMapping("/aiPostAgentService")
    public CommonResponse<Void> aiPostAgentService(@RequestBody PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg) {
        aiAgentService.aiPostAgentService(agentServiceMqMsg);
        return CommonResponse.success();
    }
}
