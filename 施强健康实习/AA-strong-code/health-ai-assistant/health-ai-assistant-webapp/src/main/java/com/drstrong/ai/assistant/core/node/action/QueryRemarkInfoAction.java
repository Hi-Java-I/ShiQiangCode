package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.tools.PrescriptionTool;
import com.drstrong.ai.assistant.core.tools.RemarkInfoTool;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 查询协同备注action
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:29 2025/8/19
 * @description ：查询协同备注action
 */
@Component(value = NodeConstant.QUERY_REMARK_INFO_NODE)
@Slf4j
public class QueryRemarkInfoAction extends AbstractNodeAction {

    @Resource
    private RemarkInfoTool remarkInfoTool;

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Map<String,Object> paramMap = new HashMap<>();
        Chat chat = (Chat)overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        RemarkInfoTool.RemarkInfoRequest remarkInfoRequest = new RemarkInfoTool.RemarkInfoRequest(chat.getDoctorUcUserId(), chat.getPatientUcUserId());
        String remarkInfo = remarkInfoTool.apply(remarkInfoRequest);
        paramMap.put(GraphParamConstant.REMARK_INFO, remarkInfo);
        return paramMap;
    }
}
