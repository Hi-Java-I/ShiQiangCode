package com.drstrong.health.assistant.service.impl;

import com.drstrong.health.assistant.bo.EfficacyEvaluationBO;
import com.drstrong.health.assistant.service.IEvaluationService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.EvaluationDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EvaluationServiceImpl implements IEvaluationService {

    @Autowired
    private ImServiceApi imServiceApi;



    @Override
    public void patientSubmitEfficacyEvaluation(EfficacyEvaluationBO bo) {
        //修改im消息
        EvaluationDTO dto = new EvaluationDTO();
        dto.setMsgId(bo.getMsgId());
        dto.setFlowResultStatus(bo.getFlowResultStatus());
        CommonResponse<Void> response = imServiceApi.efficacyEvaluation(dto);
        //修改疗效跟踪结果
        //发送im消息
    }

}
