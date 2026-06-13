package com.naiterui.ehp.bs.doctor.service.survey.impl;

import com.naiterui.ehp.bs.doctor.mapper.SurveySendMapper;
import com.naiterui.ehp.bs.doctor.service.survey.SurveyRemoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class SurveyRemoteServiceImpl implements SurveyRemoteService {

    @Autowired
    private SurveySendMapper surveySendMapper;

    @Override
    public Integer getGaugeList(Long recomId, Integer onLine) {
        return surveySendMapper.getGaugeList(recomId,onLine);
    }
}
