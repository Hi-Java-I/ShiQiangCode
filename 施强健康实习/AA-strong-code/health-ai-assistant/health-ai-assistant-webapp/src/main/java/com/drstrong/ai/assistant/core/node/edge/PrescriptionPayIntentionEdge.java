package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 处方已购意图识别
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 19:47 2025/7/3
 * @description ：处方已购意图识别
 */
@Component(value = EdgeConstant.PRESCRIPTION_PAY_INTENTION_EDGE)
@Slf4j
public class PrescriptionPayIntentionEdge extends AbstractEdgeAction {
    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.PRESCRIPTION_PAY_INTENTION_NODE).orElse(null);
        if (Objects.isNull(chatResponseFlux)) {
            return GraphResultConstant.INTENTION_MEDICINE_CONSULT;
        }
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String presPayIntention = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        if (StrUtil.isEmpty(presPayIntention)) {
            return GraphResultConstant.INTENTION_MEDICINE_CONSULT;
        }
        if (presPayIntention.contains(GraphResultConstant.INTENTION_AFTER_SALE)) {
            return GraphResultConstant.INTENTION_AFTER_SALE;
        }
        if (presPayIntention.contains(GraphResultConstant.INTENTION_CUSTOMER_SERVICE)) {
            return GraphResultConstant.INTENTION_CUSTOMER_SERVICE;
        }
        return GraphResultConstant.INTENTION_MEDICINE_CONSULT;
    }
}
