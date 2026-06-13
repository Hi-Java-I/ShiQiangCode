package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.core.node.action.AbstractNodeAction;
import com.drstrong.ai.assistant.gateway.RecommendGateway;
import com.drstrong.ai.assistant.model.constants.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 处方支付edge
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:38 2025/7/3
 * @description ：处方支付edge
 */
@Component(value = EdgeConstant.PRESCRIPTION_PAY_EDGE)
@Slf4j
public class PrescriptionPayEdge extends AbstractEdgeAction {



    public PrescriptionPayEdge(@Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        String value = (String) overAllState.value(NodeConstant.PRESCRIPTION_PAY_NODE).orElse("");
        if (StrUtil.isEmpty(value)) {
            return GraphResultConstant.PRESCRIPTION_PAY;
        }
        if (value.contains(GraphResultConstant.PRESCRIPTION_UN_PAY)) {
            return GraphResultConstant.PRESCRIPTION_UN_PAY;
        }
        return GraphResultConstant.PRESCRIPTION_PAY;
    }
}
