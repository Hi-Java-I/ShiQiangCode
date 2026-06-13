package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.tools.PatientLabelTool;
import com.drstrong.ai.assistant.core.tools.PrescriptionTool;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component(value = NodeConstant.REMINDER_MEDICINE_NODE)
@Slf4j
public class ReminderMedicineAction extends AbstractNodeAction {

    @Resource
    private PrescriptionTool prescriptionTool;
    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Map<String,Object> paramMap = new HashMap<>();
        Chat chat = (Chat)overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        PrescriptionTool.PrescriptionRequest prescriptionRequest = new PrescriptionTool.PrescriptionRequest(chat.getDoctorUcUserId(), chat.getPatientUcUserId());
        String prescription = prescriptionTool.apply(prescriptionRequest);
        paramMap.put(GraphParamConstant.PRESCRIPTION_PARAM, prescription);
        return paramMap;
    }
}
