package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.core.tools.PatientLabelTool;
import com.drstrong.ai.assistant.core.tools.PrescriptionTool;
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

import java.util.*;

/**
 * 触发处方待购服务action
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:48 2025/7/5
 * @description ：触发处方待购服务action
 */
@Component(value = NodeConstant.TRIGGER_PRESCRIPTION_SERVICE_NODE)
@Slf4j
public class TriggerPrescriptionServiceAction extends AbstractNodeAction {

    public static final String TRIGGER_PRESCRIPTION_SERVICE_PROMPT_TEMPLATE_UNICODE = "triggerPrescriptionService";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public TriggerPrescriptionServiceAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                                             @Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        handleImMsg(overAllState);
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(TRIGGER_PRESCRIPTION_SERVICE_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO,Boolean.FALSE);
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.TRIGGER_PRESCRIPTION_SERVICE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("触发处方待购服务耗时：{}", stopwatch.elapsed());
        return resultMap;
    }

    private void handleImMsg(OverAllState overAllState) {
        //处理IM信息，最新处方之后的IM消息才有效
        String recentImMsg = overAllState.value(GraphParamConstant.RECENT_IM_PARAM).map(Object::toString).orElse("{}");
        Map map = JSON.parseObject(recentImMsg, Map.class);
        if (Objects.nonNull(map.get("发送时间"))) {
            Date recentImTime = DateUtil.parse(map.get("发送时间").toString()).toJdkDate();
            List<Map> maps = overAllState.value(GraphParamConstant.PRESCRIPTION_PARAM)
                    .map(Object::toString)
                    .map(item -> JSON.parseArray(item, Map.class))
                    .orElse(null);
            if (CollUtil.isNotEmpty(maps)) {
                Date recentPrescriptionTime = maps.stream()
                        .map(item -> Optional.ofNullable(item.get("开方日期")).map(Object::toString).map(DateUtil::parse).map(DateTime::toJdkDate).orElse(new Date()))
                        .min(Date::compareTo).get();
                if (recentPrescriptionTime.after(recentImTime)) {
                    overAllState.input(Map.of(GraphParamConstant.RECENT_IM_PARAM, "{}"));
                }
            }
        }
    }

}
