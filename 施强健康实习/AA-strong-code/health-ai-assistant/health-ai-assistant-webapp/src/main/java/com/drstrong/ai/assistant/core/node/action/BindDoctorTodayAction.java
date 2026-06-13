package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.tools.BindDoctorTodayTool;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 是否当天绑定医生node
 *
 * @author ：xck
 * @version ：1.0.0
 * @date ：Created in 14:55 2025/7/8
 * @description ：是否当天绑定医生node
 */
@Component(value = NodeConstant.BIND_DOCTOR_TODAY_NODE)
@Slf4j
public class BindDoctorTodayAction extends AbstractNodeAction {

    @Resource
    private BindDoctorTodayTool bindDoctorTodayTool;

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Map<String,Object> paramMap = new HashMap<>();
        Chat chat = (Chat)overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        BindDoctorTodayTool.BindDoctorTodayRequest bindDoctorTodayRequest = new BindDoctorTodayTool.BindDoctorTodayRequest(chat.getDoctorUcUserId(), chat.getPatientUcUserId());
        String patientLabelResponse = bindDoctorTodayTool.apply(bindDoctorTodayRequest);
        paramMap.put(GraphParamConstant.BIND_TAG, patientLabelResponse);
        return paramMap;
    }
}
