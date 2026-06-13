package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.core.tools.ImRecordTool;
import com.drstrong.ai.assistant.core.tools.ReminderSummaryTool;
import com.drstrong.ai.assistant.core.tools.SelectCureRecentlyTool;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import com.google.common.base.Stopwatch;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

/**
 * @author chuangyin
 * @date 2025/10/23 11:35
 * @description 问诊生成三方小结
 */
@Component(value = NodeConstant.REMINDER_SUMMARY_NODE)
@Slf4j
public class ReminderSummaryAction extends AbstractNodeAction{
    @Resource
    private ReminderSummaryTool reminderSummaryTool;

    public static final String REMINDER_SUMMARY_SERVICE_UNICODE = "reminderSummaryService";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public ReminderSummaryAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                                 @Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(REMINDER_SUMMARY_SERVICE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO,Boolean.FALSE);
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String result = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        Map<String, Object> paramMap = new HashMap<>();
        Chat chat = (Chat) overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        ReminderSummaryTool.ReminderSummaryRequest request = new ReminderSummaryTool.ReminderSummaryRequest(chat.getDoctorUcUserId(), chat.getPatientUcUserId(),result,3);
        String cure = reminderSummaryTool.apply(request);
        log.info("问诊生成三方小结：{}，文案：{}",cure,result);
        log.info("生成三方小结服务耗时：{}", stopwatch.elapsed());
        return paramMap;
    }
}
