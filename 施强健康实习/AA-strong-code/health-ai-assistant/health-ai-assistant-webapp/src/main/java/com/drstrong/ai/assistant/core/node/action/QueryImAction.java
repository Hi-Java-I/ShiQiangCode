package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.drstrong.ai.assistant.core.tools.ImRecordTool;
import com.drstrong.ai.assistant.core.tools.PatientLabelTool;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 查询im node
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:43 2025/7/11
 * @description ：查询im node
 */
@Component(value = NodeConstant.QUERY_IM_NODE)
@Slf4j
public class QueryImAction extends AbstractNodeAction {

    @Resource
    private ImRecordTool imRecordTool;

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Map<String,Object> paramMap = new HashMap<>();
        Chat chat = (Chat)overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        ImRecordTool.ImRecordRequest imRecordRequest = new ImRecordTool.ImRecordRequest(chat.getDoctorUcUserId(), chat.getPatientUcUserId());
        String imRecord = imRecordTool.apply(imRecordRequest);
        JSONArray jsonArray = JSON.parseArray(imRecord);
        paramMap.put(GraphParamConstant.IM_PARAM, imRecord);
        if (CollUtil.isNotEmpty(jsonArray)) {
            paramMap.put(GraphParamConstant.RECENT_IM_PARAM, JSON.toJSONString(jsonArray.get(0)));
        }else {
            paramMap.put(GraphParamConstant.RECENT_IM_PARAM, "{}");
        }
        return paramMap;
    }
}
