package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.tools.PatientLabelTool;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.gateway.PatientGateway;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 查询患者node
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:55 2025/7/8
 * @description ：查询患者node
 */
@Component(value = NodeConstant.QUERY_PATIENT_NODE)
@Slf4j
public class QueryPatientAction extends AbstractNodeAction {

    @Resource
    private PatientLabelTool patientLabelTool;

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Map<String,Object> paramMap = new HashMap<>();
        Chat chat = (Chat)overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        PatientLabelTool.PatientLabelRequest patientLabelRequest = new PatientLabelTool.PatientLabelRequest(chat.getDoctorUcUserId(), chat.getPatientUcUserId());
        String patientLabelResponse = patientLabelTool.apply(patientLabelRequest);
        paramMap.put(GraphParamConstant.PATIENT_PARAM, patientLabelResponse);
        return paramMap;
    }
}
