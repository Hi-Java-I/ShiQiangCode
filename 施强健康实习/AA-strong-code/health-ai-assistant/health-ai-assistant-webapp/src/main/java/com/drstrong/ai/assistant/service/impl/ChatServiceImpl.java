package com.drstrong.ai.assistant.service.impl;

import cn.hutool.core.lang.UUID;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.ai.assistant.core.graph.GraphFactory;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.Optional;

/**
 * 聊天service impl
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:21 2025/7/4
 * @description ：聊天service impl
 */
@Service
@Slf4j
public class ChatServiceImpl implements ChatService {
    @Override
    public String call(Chat chat) {
        log.info("ChatServiceImpl.call chat:{}", JSONObject.toJSONString(chat));
        OverAllState overAllState = getOverAllState(chat);
        Map<String, Object> data = overAllState.data();
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>)data.get(GraphParamConstant.RESPONSE_PARAM);
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String result = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        return result;
    }


    @Override
    public Flux<String> stream(Chat chat) {
        OverAllState overAllState = getOverAllState(chat);
        Map<String, Object> data = overAllState.data();
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>)data.get(GraphParamConstant.RESPONSE_PARAM);
        return chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
    }

    @NotNull
    private static OverAllState getOverAllState(Chat chat) {
        try {
            CompiledGraph graph = GraphFactory.getGraphByBizType(chat.getBizType());
            RunnableConfig config = RunnableConfig.builder().threadId(UUID.fastUUID().toString()).build();
            Optional<OverAllState> result = graph.invoke(Map.of
                    (GraphParamConstant.REQUEST_PARAM, chat,
                            GraphParamConstant.QUESTION_PARAM, chat.getUserContent()), config);
            OverAllState overAllState = result.get();
            return overAllState;
        }catch (Exception e) {
            log.error("graph invoke error:{}", e);
            throw new RuntimeException("graph执行失败");
        }


    }
}
