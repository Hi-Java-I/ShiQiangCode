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
 * 安全回复判断
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:40 2025/7/12
 * @description ：安全回复判断
 */
@Component(value = NodeConstant.ANSWER_PROTECT_JUDGE_NODE)
@Slf4j
public class AnswerProtectJudgeAction extends AbstractNodeAction {

    public static final String ANSWER_PROTECT_JUDGE_PROMPT_TEMPLATE_UNICODE = "answerProtectJudge";
    private final AiPromptTemplateMapper aiPromptTemplateMapper;
    private final AiKeyWordMapper aiKeyWordMapper;

    public AnswerProtectJudgeAction(AiPromptTemplateMapper aiPromptTemplateMapper,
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
        List<AiKeyWordDO> aiKeyWordDOList = aiKeyWordMapper.selectByKeyWordType(KeyWordTypeEnum.PROHIBITED_WORDS.getType());
        String keyword = aiKeyWordDOList.stream().map(AiKeyWordDO::getKeyWord).collect(Collectors.joining(";"));
        overAllState.input(Map.of(GraphParamConstant.PROHIBITED_WORDS, keyword));
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(ANSWER_PROTECT_JUDGE_PROMPT_TEMPLATE_UNICODE);
        // 调整response
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.ANSWER_PROTECT_JUDGE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("安全回复判断Action耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
