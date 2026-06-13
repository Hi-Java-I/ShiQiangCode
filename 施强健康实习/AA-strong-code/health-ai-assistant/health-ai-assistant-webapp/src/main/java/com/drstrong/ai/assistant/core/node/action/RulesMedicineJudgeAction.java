package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.tools.PrescriptionRequireTool;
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
 * @author chuangyin
 * @date 2025/10/18 16:41
 * @description: 是否是规则内药物API
 */
@Component(value = NodeConstant.RULES_MEDICINE_JUDGE_NODE)
@Slf4j
public class RulesMedicineJudgeAction extends AbstractNodeAction{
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
