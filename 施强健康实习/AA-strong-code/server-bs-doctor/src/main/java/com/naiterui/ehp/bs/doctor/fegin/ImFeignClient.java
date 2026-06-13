package com.naiterui.ehp.bs.doctor.fegin;

import com.naiterui.ehp.bp.bo.survey.SurveyFormSendBO;
import com.naiterui.ehp.bp.bo.survey.SurveyPlanSendBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * IM相关内部接口
 */
@FeignClient(name = "ai", url = "${ehp.domain.ai}", configuration = FeignConfiguration.class)
public interface ImFeignClient {

    @PostMapping("inner/sendSurveyPlan")
    Long sendSurveyPlan(@RequestBody SurveyPlanSendBO surveyPlanSendVO);

    @PostMapping("inner/sendSurveyForm")
    Long sendSurveyForm(@RequestBody SurveyFormSendBO surveyFormSendVO);
    
    @PostMapping("inner/resetOfflineMessage")
    void resetOfflineMessage(@RequestParam Long doctorId);

    /**
     * 通知医助授权状态改边
     * @param doctorId
     * @param patientId
     * @param isAuthorized
     * @param releation
     */
    @GetMapping("inner/modify/assistant/authorized")
    void modifyMessageToAssistant(@RequestParam("doctorId")Long doctorId, @RequestParam("patientId")Long patientId, 
    		@RequestParam("isAuthorized")Boolean isAuthorized,@RequestParam("releation") Integer releation);
}
