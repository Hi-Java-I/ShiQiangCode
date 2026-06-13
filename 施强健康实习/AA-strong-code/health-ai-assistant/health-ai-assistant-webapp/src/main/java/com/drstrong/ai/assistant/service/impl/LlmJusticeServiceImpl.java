package com.drstrong.ai.assistant.service.impl;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.drstrong.ai.assistant.core.graph.GraphFactory;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.pojo.DO.AiLlmJusticeDO;
import com.drstrong.ai.assistant.service.LlmJusticeSaveService;
import com.drstrong.ai.assistant.service.LlmJusticeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class LlmJusticeServiceImpl implements LlmJusticeService {

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private LlmJusticeSaveService llmJusticeSaveService;

    @Override
    public String llmJusticeCall(Chat chat, String agentReply) {
        OverAllState overAllState = getOverAllState(chat, agentReply);
        Map<String, Object> data = overAllState.data();
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) data.get(GraphParamConstant.RESPONSE_PARAM);
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String result = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        System.out.println("大法官输出：" + result);
        try {
            // 解析JSON结果到DO
            assert result != null;
            result = extractJsonContent(result);
            AiLlmJusticeDO aiLlmJusticeDO = objectMapper.readValue(result, AiLlmJusticeDO.class);
            // 设置chatId等信息
            aiLlmJusticeDO.setChatId(chat.getChatId());
            aiLlmJusticeDO.setQuestion(chat.getUserContent());
            aiLlmJusticeDO.setAgentReply(agentReply);
            aiLlmJusticeDO.setBaselineReply((String) data.get(GraphParamConstant.BASELINE_REPLY_PARAM));
            log.info("大法官评判结果生成成功, chatId: {}, aiLlmJusticeDO: {}", chat.getChatId(), aiLlmJusticeDO);
            aiLlmJusticeDO.setChatId(chat.getChatId());
            // 使用新的Service保存
            boolean saved = llmJusticeSaveService.saveJusticeResult(aiLlmJusticeDO);
            if (saved) {
                log.info("保存大法官评判结果成功, chatId: {}, aiLlmJusticeDO: {}", chat.getChatId(), aiLlmJusticeDO);
            } else {
                log.warn("保存大法官评判结果失败, chatId: {}", chat.getChatId());
            }
        } catch (Exception e) {
            log.error("解析或保存大法官评判结果失败, chatId: {}, error: ", chat.getChatId(), e);
        }
        return result;
    }

    @NotNull
    private static OverAllState getOverAllState(Chat chat, String agentReply) {
        CompiledGraph compiledGraph = GraphFactory.getGraphByBizType(chat.getBizType());
        Optional<OverAllState> result = compiledGraph.invoke(Map.of(GraphParamConstant.REQUEST_PARAM, chat,
                GraphParamConstant.QUESTION_PARAM, chat.getUserContent(),
                GraphParamConstant.AGENT_REPLY_PARAM, agentReply));
        OverAllState overAllState = result.get();
        return overAllState;
    }

    private String extractJsonContent(String text) {
        // 1. 去除开头的 ```json 标记
        String processed = text.replaceAll("^```json\\s*", "");
        // 2. 去除结尾的 ``` 标记
        processed = processed.replaceAll("\\s*```$", "");
        // 3. 去除可能的空行
        processed = processed.trim();
        return processed;
    }
}
