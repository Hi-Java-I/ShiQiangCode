package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.core.tools.PrescriptionTool;
import com.drstrong.ai.assistant.gateway.RecommendGateway;
import com.drstrong.ai.assistant.model.constants.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 处方支付判断node
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:48 2025/7/10
 * @description ：处方支付判断node
 */
@Component(value = NodeConstant.PRESCRIPTION_PAY_NODE)
@Slf4j
public class PresecriptionPayAction extends AbstractNodeAction {

    public PresecriptionPayAction(@Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();
        String prescriptionStr = overAllState.value(GraphParamConstant.PRESCRIPTION_PARAM, String.class).get();
        //原来的需求是按照患者已支付或未支付，路由到导购还是售后服务智能体，后来需求调整为患者购买处方，AI服务中断，所以直接返回未支付
        resultMap.put(NodeConstant.PRESCRIPTION_PAY_NODE, GraphResultConstant.PRESCRIPTION_UN_PAY);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, GraphResultConstant.PRESCRIPTION_UN_PAY);
        if (StrUtil.isEmpty(overAllState.data().get(GraphParamConstant.KNOWLEDGE_PARAM).toString())) {
            resultMap.put(GraphParamConstant.KNOWLEDGE_PARAM, "");
        }
        return resultMap;
    }
}
