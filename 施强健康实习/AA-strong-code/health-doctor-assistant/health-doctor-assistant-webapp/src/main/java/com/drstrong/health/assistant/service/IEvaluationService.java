package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.bo.EfficacyEvaluationBO;

public interface IEvaluationService {

    /**
     * 患者提交疗效跟踪评价
     * @param bo
     */
    void patientSubmitEfficacyEvaluation(EfficacyEvaluationBO bo);

}
