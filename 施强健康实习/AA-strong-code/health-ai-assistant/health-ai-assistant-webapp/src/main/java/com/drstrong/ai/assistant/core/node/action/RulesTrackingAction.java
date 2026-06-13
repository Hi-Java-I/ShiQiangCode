package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.tools.PrescriptionRequireTool;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author chuangyin
 * @date 2025/10/30 21:33
 * @description 跟踪判断药物是否购买
 */
@Component(value= NodeConstant.RULES_TRACKING_NODE)
@Slf4j
public class RulesTrackingAction extends AbstractNodeAction{
    @Resource
    private PrescriptionRequireTool prescriptionRequireTool;


    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Map<String, Object> paramMap = new HashMap<>();
        Chat chat = (Chat) overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        PrescriptionRequireTool.PrescriptionRequireRequest request = new PrescriptionRequireTool.PrescriptionRequireRequest(chat.getDoctorUcUserId(), chat.getPatientUcUserId());
        String cure = prescriptionRequireTool.apply(request);
        paramMap.put(GraphParamConstant.RULES_MEDICINE, cure);
        return paramMap;
    }
}
