package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.tools.SelectCureRecentlyTool;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: zsy
 * @Date: 2025/10/16 17:07
 */
@Component(value = NodeConstant.QUERY_CURE_RESERVE_DETAIL_NODE)
@Slf4j
public class QueryCureReserveDetailAction extends AbstractNodeAction {

    @Resource
    private SelectCureRecentlyTool cureRecentlyTool;

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Map<String, Object> paramMap = new HashMap<>();
        Chat chat = (Chat) overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        SelectCureRecentlyTool.SelectCureRecentlyRequest request = new SelectCureRecentlyTool.SelectCureRecentlyRequest(chat.getDoctorUcUserId(), chat.getPatientUcUserId());
        String cure = cureRecentlyTool.apply(request);
        paramMap.put(GraphParamConstant.CURE_RESERVE_DETAIL, cure);
        return paramMap;
    }
}
