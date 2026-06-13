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
 * 处方未购意图判断edge
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 19:26 2025/7/3
 * @description ：处方未购意图判断edge
 */
@Component(value = EdgeConstant.PRESCRIPTION_UN_PAY_INTENTION_EDGE)
@Slf4j
public class PrescriptionUnPayIntentionEdge extends AbstractEdgeAction {

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.PRESCRIPTION_UN_PAY_INTENTION_NODE).orElse(null);
        if (Objects.isNull(chatResponseFlux)) {
            return GraphResultConstant.INTENTION_MEDICINE_CONSULT;
        }
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String prescriptionUnPayIntention = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        if (StrUtil.isEmpty(prescriptionUnPayIntention)) {
            return GraphResultConstant.INTENTION_MEDICINE_CONSULT;
        }
        if (prescriptionUnPayIntention.contains(GraphResultConstant.INTENTION_SHOPPING_GUIDE)) {
            return GraphResultConstant.INTENTION_SHOPPING_GUIDE;
        }
        if (prescriptionUnPayIntention.contains(GraphResultConstant.INTENTION_CUSTOMER_SERVICE)) {
            return GraphResultConstant.INTENTION_CUSTOMER_SERVICE;
        }
        return GraphResultConstant.INTENTION_MEDICINE_CONSULT;
    }
}
