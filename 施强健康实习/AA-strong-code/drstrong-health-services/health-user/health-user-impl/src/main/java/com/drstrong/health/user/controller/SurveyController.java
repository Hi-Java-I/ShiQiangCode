package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.SurveyFacade;
import com.drstrong.health.user.dto.request.SurveyAnswerParam;
import com.drstrong.health.user.service.survey.ISurveyService;
import com.drstrong.health.user.vo.survery.SurveyDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author: zkp
 * @date: 2021/9/6
 */

@RestController
@RequestMapping("/user/survey")
public class SurveyController implements SurveyFacade {


    @Autowired
    private ISurveyService surveyService;

    @Override
    public Result<SurveyDetailVO> getSurveyDetail(@RequestParam Long surveyId, @RequestParam Long surveySendId){
        return surveyService.getDetail(surveyId, surveySendId);
    }

    @Override
    public Result<Void> answer(@RequestBody SurveyAnswerParam param) {
        return surveyService.answer(param);
    }


}
