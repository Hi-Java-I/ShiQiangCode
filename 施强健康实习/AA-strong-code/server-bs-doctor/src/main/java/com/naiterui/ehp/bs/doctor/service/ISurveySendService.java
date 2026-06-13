package com.naiterui.ehp.bs.doctor.service;

import com.drstrong.health.common.dto.survey.BatchSurveySendDTO;
import com.naiterui.ehp.bs.doctor.dto.SurveyAdminSendDTO;

/**
 * 随访量表发送服务
 *
 * @author zws
 */
public interface ISurveySendService {

    /**
     * 系统发送量表
     */
    Long sendSurveyByAdmin(SurveyAdminSendDTO surveyAdminSendDTO);

    void batchSurveySendDTO(BatchSurveySendDTO batchSurveySendDTO);

    void batchSurveySendDTOV2(BatchSurveySendDTO batchSurveySendDTO);
}
