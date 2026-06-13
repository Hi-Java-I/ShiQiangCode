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
 * 聊天结束判断action
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:54 2025/9/9
 * @description ：聊天结束判断action
 */
@Component(value = NodeConstant.CHAT_OVER_JUDGE_NODE)
@Slf4j
public class ChatOverJudgeAction extends AbstractNodeAction {

    public static final String CHAT_OVER_JUDGE_PROMPT_TEMPLATE_UNICODE = "chatOverJudge";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;
    private final AiKeyWordMapper aiKeyWordMapper;

    public ChatOverJudgeAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                               AiKeyWordMapper aiKeyWordMapper,
                               @Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.aiKeyWordMapper = aiKeyWordMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        //查询违禁词
        List<AiKeyWordDO> aiKeyWordDOList = aiKeyWordMapper.selectByKeyWordType(KeyWordTypeEnum.OVER_WORD.getType());
        String keyword = aiKeyWordDOList.stream().map(AiKeyWordDO::getKeyWord).collect(Collectors.joining("。\n"));
        overAllState.input(Map.of(GraphParamConstant.OVER_WORD, keyword));
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(CHAT_OVER_JUDGE_PROMPT_TEMPLATE_UNICODE);
        // 调整response
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.CHAT_OVER_JUDGE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("结束性用语判断Action耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
