package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import com.google.common.base.Stopwatch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author chuangyin
 * @date 2025/10/25 15:33
 * @description 重写
 */
@Component(value= NodeConstant.PATIENT_PRIVATE_RAG_REWRITE_NODE)
@Slf4j
public class PatientPrivateRewriteAction extends AbstractNodeAction{
    public static final String PATIENT_PRIVATE_RAG_REWRITE_PROMPT_TEMPLATE_UNICODE = "patientPrivateRewrite";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public PatientPrivateRewriteAction(AiPromptTemplateMapper aiPromptTemplateMapper, @Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        /*
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(PATIENT_PRIVATE_RAG_REWRITE_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String questionRewrite = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.PATIENT_PRIVATE_RAG_REWRITE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.QUESTION_REWRITE_PARAM, questionRewrite);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
         */
        // 私聊问题太宽泛，改写之后方向出现明显偏差，私聊重写节点暂时先不调用模型，直接把问题传递过去
        Map<String,Object> resultMap = new HashMap<>();
        Optional<Chat> chat = overAllState.value(GraphParamConstant.REQUEST_PARAM, Chat.class);
        String question = chat.map(Chat::getUserContent).orElse("");
        resultMap.put(GraphParamConstant.QUESTION_REWRITE_PARAM, question);
        log.info("问题重写节点耗时: {}", stopwatch.elapsed());
        return resultMap;
    }
}
