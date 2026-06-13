package com.drstrong.ai.assistant.core.advisors;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.mapper.AiAnswerLogMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.pojo.DO.AiAnswerLogDO;
import com.google.common.base.Stopwatch;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.ai.chat.client.ChatClientMessageAggregator;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.model.ModelOptionsUtils;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Date;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/**
 * 施强AI日志advisor
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:30 2025/8/5
 * @description ：施强AI日志advisor，仿造SimpleLoggerAdvisor进行改写
 */
@Component
@Slf4j
public class StrongLoggerAdvisor implements CallAdvisor, StreamAdvisor {

    public static final Function<ChatClientRequest, String> DEFAULT_REQUEST_TO_STRING = ChatClientRequest::toString;
    public static final Function<ChatResponse, String> DEFAULT_RESPONSE_TO_STRING = ModelOptionsUtils::toJsonStringPrettyPrinter;
    private final Function<ChatClientRequest, String> requestToString;
    private final Function<ChatResponse, String> responseToString;
    private final int order;

    @Resource
    private AiAnswerLogMapper aiAnswerLogMapper;

    public StrongLoggerAdvisor() {
        this(DEFAULT_REQUEST_TO_STRING, DEFAULT_RESPONSE_TO_STRING, 0);
    }

    public StrongLoggerAdvisor(int order) {
        this(DEFAULT_REQUEST_TO_STRING, DEFAULT_RESPONSE_TO_STRING, order);
    }

    public StrongLoggerAdvisor(@Nullable Function<ChatClientRequest, String> requestToString, @Nullable Function<ChatResponse, String> responseToString, int order) {
        this.requestToString = requestToString != null ? requestToString : DEFAULT_REQUEST_TO_STRING;
        this.responseToString = responseToString != null ? responseToString : DEFAULT_RESPONSE_TO_STRING;
        this.order = order;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        Stopwatch stopwatch = Stopwatch.createStarted();
        this.logRequest(chatClientRequest, stopwatch);
        ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);
        this.logResponse(chatClientResponse, stopwatch);
        return chatClientResponse;
    }
    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain) {
        Stopwatch stopwatch = Stopwatch.createStarted();
        this.logRequest(chatClientRequest, stopwatch);
        Flux<ChatClientResponse> chatClientResponses = streamAdvisorChain.nextStream(chatClientRequest);
        return (new ChatClientMessageAggregator()).aggregateChatClientResponse(chatClientResponses, item -> logResponse(item, stopwatch));
    }

    private void logRequest(ChatClientRequest request, Stopwatch stopwatch) {
        String traceId = AbstractChatModel.getTraceId();
        MDC.put("traceId", traceId);
        Chat chat = (Chat)request.context().get(ChatModelConstant.CHAT_BO);
        AiAnswerLogDO aiAnswerLogDO = new AiAnswerLogDO()
                .setChatId(chat.getChatId())
                .setTraceId(traceId)
                .setQuestion(Optional.ofNullable(chat.getUserContent()).map(question -> StrUtil.sub(question, 0, 1000)).orElse(StrUtil.EMPTY))
                .setUserContext(this.requestToString.apply(request));
        aiAnswerLogDO.setCreatedBy(0L);
        aiAnswerLogDO.setCreatedAt(new Date());
        aiAnswerLogDO.setChangedBy(0L);
        aiAnswerLogDO.setChangedAt(new Date());
        aiAnswerLogMapper.insert(aiAnswerLogDO);
        request.context().put("logId", aiAnswerLogDO.getId());
        log.info("request: {}, 耗时: {}", this.requestToString.apply(request), stopwatch.elapsed().toMillis());
    }

    private void logResponse(ChatClientResponse chatClientResponse, Stopwatch stopwatch) {
        String traceId = AbstractChatModel.getTraceId();
        MDC.put("traceId", traceId);
        String logId = chatClientResponse.context().get("logId").toString();
        CompletableFuture.runAsync(() -> {
            aiAnswerLogMapper.update(Wrappers.lambdaUpdate(AiAnswerLogDO.class)
                    .eq(AiAnswerLogDO::getId, logId)
                    .set(AiAnswerLogDO::getAnswerContext, this.responseToString.apply(chatClientResponse.chatResponse())));
        });
        log.info("response: {}, 耗时: {}", this.responseToString.apply(chatClientResponse.chatResponse()), stopwatch.elapsed().toMillis());
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
    @Override
    public int getOrder() {
        return this.order;
    }

}
