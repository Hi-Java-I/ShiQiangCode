package com.drstrong.health.message.ai.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.message.ai.*;
import com.drstrong.health.message.ai.properties.AIProperties;
import com.drstrong.health.message.ai.service.AIService;
import com.netflix.hystrix.contrib.javanica.annotation.HystrixCommand;
import com.netflix.hystrix.contrib.javanica.annotation.HystrixProperty;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/ai")
public class AIController {

    @Resource
    private AIService aiService;

    @Resource
    private AIProperties aiProperties;

    /**
     * https://agi.leke.cn/#/
     */
    @PostMapping("/question-answer")
    @ApiOperation(value = "问题答案")
    @HystrixCommand(fallbackMethod = "executeFallback", commandProperties = { @HystrixProperty(name="execution.isolation.strategy", value = "SEMAPHORE") })
    Result<AIResultResponse> questionAnswer(@RequestBody AIResultRequest aiResultRequest) {
        return Result.success(aiService.questionAnswer(aiResultRequest));
    }

    /**
     * AI知识库-AI流式问答
     *
     * @return
     */
    @PostMapping(value = "/stream/question-answer", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Result<AIResultResponse>> streamQuestionAnswer(@RequestBody AIResultRequest aiResultRequest) {
        return aiService.questionStreamAnswer(aiResultRequest);
    }

    @PostMapping("/msg/history")
    @ApiOperation(value = "查询AI历史记录")
    Result<AIHistoryMsgResponse> msgHistory(@RequestBody AIHistoryRequest aiHistoryRequest) {
        return Result.success(aiService.msgHistory(aiHistoryRequest));
    }

    @GetMapping("/question-answer-limit-time")
    @ApiOperation(value = "问题答案")
    Result<Integer> questionAnswerLimitTime() {
        return Result.success(aiProperties.getExpireTime());
    }

    /**
     * IM群聊-AI流式问答
     *
     * @return
     */
    @PostMapping(value = "/group/stream/question-answer", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Result<AIResultResponse>> groupStreamQuestionAnswer(@RequestBody AIResultRequest aiResultRequest) {
        return aiService.groupQuestionStreamAnswer(aiResultRequest);
    }


    public Result<AIResultResponse> executeFallback(@RequestBody AIResultRequest aiResultRequest, Throwable e) {
        log.info("executeFallback，", e);
        return Result.success(new AIResultResponse("AI小君努力中，请稍后再试", aiResultRequest.getUui(), aiProperties.getExpireTime().longValue(), UserUtil.getRole()));
    }
}
