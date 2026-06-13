package com.naiterui.ehp.bs.patient.feign;


import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bs.patient.dto.evaluation.EfficacyEvaluationDTO;
import com.naiterui.ehp.bs.patient.dto.evaluation.EfficacyEvaluationNewDTO;
import com.naiterui.ehp.bs.patient.dto.evaluation.EfficacyFeedbackDTO;
import com.naiterui.ehp.bs.patient.dto.evaluation.SatisfactionEvaluationDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient(name = "health-doctor-assistant")
public interface DoctorAssistantFeignClient {


    /**
     * 黑名单校验
     *
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/inner/doctor-assistant/checkDoctorBlackList")
    CommonResponse<Boolean> checkDoctorBlackList(@RequestParam("ucDoctorId") Long ucDoctorId);

    /**
     * 工单事件
     *
     * @param request
     */
    @PostMapping(value = "/inner/mq/doctorAssistant/sendEventHandle")
    void sendEventHandle(@RequestBody WorkOrderEventRequest request);


    /**
     * 提交疗效评价
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/doctor-assistant/patientSubmitEfficacyEvaluation")
    CommonResponse<Boolean> submitEfficacyEvaluation(@RequestBody EfficacyEvaluationDTO dto);


    /**
     * 提交满意度评价
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/doctor-assistant/patientSubmitSatisfactionEvaluation")
    CommonResponse<Boolean> submitSatisfactionEvaluation(@RequestBody SatisfactionEvaluationDTO dto);

    /**
     * 提交疗效评价
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/doctor-assistant/patientSubmitEfficacyEvaluationNew")
    CommonResponse<Boolean> submitEfficacyEvaluationNew(@RequestBody EfficacyEvaluationNewDTO dto);

    /**
     * 提交疗效反馈
     * @param dto
     * @return
     */
    @PostMapping("/inner/doctor-assistant/patientSubmitFeedback")
    CommonResponse<Boolean> pushEfficacyFeedback(@RequestBody EfficacyFeedbackDTO dto);
}
