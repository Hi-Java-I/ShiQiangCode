package com.drstrong.ai.assistant.core.node.action;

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
import com.google.common.base.Stopwatch;
import jakarta.annotation.Resource;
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
 * @Author: zsy
 * @Date: 2025/10/25 10:25
 * 引导复诊日期确认节点
 */
@Component(value = NodeConstant.GUIDE_FOLLOW_UP_DATE_CONFIRMATION_JUDGE_NODE)
@Slf4j
public class GuideFollowUpDateConfirmationAction extends AbstractNodeAction {

    public static final String GUIDE_FOLLOW_UP_DATE_CONFIRMATION_JUDGE_NODE_TEMPLATE_UNICODE = "guideFollowUpDateConfirmationJudge";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    @Resource
    private AiKeyWordMapper aiKeyWordMapper;

    public GuideFollowUpDateConfirmationAction(@Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel,
                                             AiPromptTemplateMapper aiPromptTemplateMapper) {
        this.chatModel = chatModel;
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        List<AiKeyWordDO> aiKeyWordDOS = aiKeyWordMapper.selectByKeyWordType(KeyWordTypeEnum.KNOWLEDGE_BASE.getType());
        String knowledgeBase = aiKeyWordDOS.stream().map(AiKeyWordDO::getKeyWord).collect(Collectors.joining("。\n"));
        overAllState.input(Map.of(GraphParamConstant.KNOWLEDGE_BASE, knowledgeBase));
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(GUIDE_FOLLOW_UP_DATE_CONFIRMATION_JUDGE_NODE_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.TRUE);
        // 判断结果添加入graph上下文
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.GUIDE_FOLLOW_UP_DATE_CONFIRMATION_JUDGE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("引导复诊日期确认节点耗时: {}", stopwatch.elapsed());
        return resultMap;
    }
}