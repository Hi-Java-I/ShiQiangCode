package com.drstrong.ai.assistant.service.impl;

import cn.hutool.core.lang.UUID;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.drstrong.ai.assistant.core.graph.GraphFactory;
import com.drstrong.ai.assistant.core.node.action.OcrNodeAction;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.enums.BizTypeEnum;
import com.drstrong.ai.assistant.service.OcrService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * @author liuyi
 */
@Service
@Slf4j
public class OcrServiceImpl implements OcrService {

    @Autowired
    private OcrNodeAction ocrNodeAction;

    @Override
    public String ocr(String text) throws Exception {
        log.info("ocr 调用，text:{}", text);
        Chat chat = new Chat();
        chat.setChatId(UUID.fastUUID().toString());
        chat.setUserContent(text);
        chat.setBizType(BizTypeEnum.CHAT.getBizType());
        OverAllState overAllState = getOverAllState(chat);
        Map<String, Object> apply = ocrNodeAction.apply(overAllState);
        Object o = apply.get(GraphParamConstant.RESPONSE_PARAM);
        ChatResponse chatResponse = o instanceof ChatResponse ? (ChatResponse) o : null;
        return Optional.ofNullable(chatResponse)
                .map(ChatResponse::getResult)
                .map(Generation::getOutput)
                .map(AssistantMessage::getText)
                .orElse("");
    }

    @NotNull
    private static OverAllState getOverAllState(Chat chat) {
        CompiledGraph graph = GraphFactory.getGraphByBizType(chat.getBizType());
        Optional<OverAllState> result = graph.invoke(Map.of
                (GraphParamConstant.REQUEST_PARAM, chat,
                        GraphParamConstant.QUESTION_PARAM, chat.getUserContent()));
        OverAllState overAllState = result.get();
        return overAllState;
    }
}
