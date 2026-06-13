package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.core.util.RandomUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.mapper.AiKeyWordMapper;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.model.enums.KeyWordTypeEnum;
import com.drstrong.ai.assistant.pojo.DO.AiKeyWordDO;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author chuangyin
 * @date 2025/10/25 14:17
 * @description 私聊问题预测
 */
@Component(value= NodeConstant.PATIENT_PRIVATE_QUESTION_FORECAST_NODE)
@Slf4j
public class PatientPrivateQuestionForecastAction extends AbstractNodeAction{
    public static final String PATIENT_PRIVATE_QUESTION_FORECAST_PROMPT_TEMPLATE_UNICODE = "patientPrivateQuestionForecast";
    private final AiPromptTemplateMapper aiPromptTemplateMapper;
    private final AiKeyWordMapper aiKeyWordMapper;
    public PatientPrivateQuestionForecastAction(AiPromptTemplateMapper aiPromptTemplateMapper, AiKeyWordMapper aiKeyWordMapper, @Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.aiKeyWordMapper = aiKeyWordMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(PATIENT_PRIVATE_QUESTION_FORECAST_PROMPT_TEMPLATE_UNICODE);
        //添加标签随机值
        boolean label = RandomUtil.randomBoolean();
        overAllState.input(Map.of(GraphParamConstant.LABEL_RESULT, label));
        List<AiKeyWordDO> aiKeyWordDOS = aiKeyWordMapper.selectByKeyWordType(KeyWordTypeEnum.KNOWLEDGE_BASE.getType());
        String knowledgeBase = aiKeyWordDOS.stream().map(AiKeyWordDO::getKeyWord).collect(Collectors.joining("。\n"));
        overAllState.input(Map.of(GraphParamConstant.KNOWLEDGE_BASE, knowledgeBase));
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.TRUE);
        // 判断结果添加入graph上下文
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.PATIENT_PRIVATE_QUESTION_FORECAST_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        return resultMap;
    }
}
