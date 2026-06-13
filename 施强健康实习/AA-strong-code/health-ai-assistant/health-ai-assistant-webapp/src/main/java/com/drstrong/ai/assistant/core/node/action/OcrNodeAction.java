package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component(value = NodeConstant.OCR_NODE)
@Slf4j
public class OcrNodeAction extends AbstractNodeAction {

    public static final String OCR_UNICODE = "ocrAnalyse";
    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public OcrNodeAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                         @Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(OCR_UNICODE);
        // 调整response
        long start = System.currentTimeMillis();
        log.info(" OcrNodeAction开始执行");
        ChatResponse chatResponse = getChatResponse(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        log.info(" OcrNodeAction执行结束,{} ", (System.currentTimeMillis() - start));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.OCR_NODE, chatResponse);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponse);
        return resultMap;
    }
}
