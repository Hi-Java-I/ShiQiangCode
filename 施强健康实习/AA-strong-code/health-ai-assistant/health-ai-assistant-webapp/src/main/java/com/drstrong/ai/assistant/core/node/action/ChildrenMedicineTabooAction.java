package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.NodeOutput;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.fastjson.JSON;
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
import org.bsc.async.AsyncGenerator;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 儿童用药禁忌action
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:12 2025/8/27
 * @description ：儿童用药禁忌action
 */
@Component(value = NodeConstant.CHILDREN_MEDICINE_TABOO_NODE)
@Slf4j
public class ChildrenMedicineTabooAction extends AbstractNodeAction {

    public static final String CHILDREN_MEDICINE_TABOO_PROMPT_TEMPLATE_UNICODE = "childrenMedicineTaboo";
    public static final Integer CHILDREN_AGE = 12;

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public ChildrenMedicineTabooAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                           @Qualifier(ChatModelConstant.STRONG_RAG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }


    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        String childrenMedicineTaboo = StrUtil.EMPTY;
        String patientJson = overAllState.value(GraphParamConstant.PATIENT_PARAM).map(Object::toString).orElse("{}");
        Map patientMap = JSON.parseObject(patientJson, Map.class);
        String patientAge = patientMap.get("患者年龄").toString();
        Map<String,Object> resultMap = new HashMap<>();
        if (NumberUtil.isNumber(patientAge) && CHILDREN_AGE.compareTo(Integer.parseInt(patientAge)) > 0) {
            AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(CHILDREN_MEDICINE_TABOO_PROMPT_TEMPLATE_UNICODE);
            Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
            Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
            childrenMedicineTaboo = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
            resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        }
        resultMap.put(NodeConstant.CHILDREN_MEDICINE_TABOO_NODE, childrenMedicineTaboo);
        resultMap.put(GraphParamConstant.AGE_TABOO, childrenMedicineTaboo);
        log.info("儿童用药禁忌Action耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
