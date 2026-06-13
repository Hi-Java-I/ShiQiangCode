package com.naiterui.ehp.bs.patient.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.naiterui.ehp.bp.bo.im.ApplyInterviewPramsBO;
import com.naiterui.ehp.bp.bo.im.PatientMsgSendBO;
import com.naiterui.ehp.bp.bo.im.PatientMsgSendParamBO;
import com.naiterui.ehp.bp.bo.survey.SurveyResultSendBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;

/**
 * @author guoyongxiang
 * @date 2019-07-11 15:26
 * @since 1.0.0
 */
@FeignClient(name = "im", url = "${ehp.domain.im}", configuration = FeignConfiguration.class)
public interface ImFeginClient {

    /**
     * @param msgSendParamBO
     *
     * @return
     *
     * @throws BusinessException
     */
    @PostMapping("inner/message/send")
    PatientMsgSendBO wxMessageSend(PatientMsgSendParamBO msgSendParamBO) throws BusinessException;

    @GetMapping("inner/createGroup")
    void createGroup(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId);

    /**
     * 发起问诊
     * @param applyInterviewPramsBO
     */
    @PostMapping("inner/session/applyInterview")
    void applyInquiry(@RequestBody ApplyInterviewPramsBO applyInterviewPramsBO);

    @GetMapping("inner/modify/assistant/authorized")
    void modifyMessageToAssistant(@RequestParam("doctorId")Long doctorId,@RequestParam("patientId")Long patientId,@RequestParam("isAuthorized")Boolean isAuthorized,@RequestParam("releation") Integer releation);

    /**
     * 发送问卷结果消息
     */
    @PostMapping("inner/sendSurveyResult")
    Long sendSurveyResult(@RequestBody SurveyResultSendBO surveyResultSendVO);

    /**
     * 发起问诊前校验
     * @param doctorId
     * @param patientId
     */
    @GetMapping("/inner/check")
    void check(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId) throws Exception ;
    
}
