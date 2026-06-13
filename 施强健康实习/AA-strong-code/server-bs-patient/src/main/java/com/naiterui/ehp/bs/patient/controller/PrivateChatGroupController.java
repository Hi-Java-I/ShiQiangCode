package com.naiterui.ehp.bs.patient.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.domain.vo.CreateGroupVO;
import com.naiterui.ehp.bs.patient.dto.evaluation.EfficacyEvaluationDTO;
import com.naiterui.ehp.bs.patient.dto.evaluation.EfficacyEvaluationNewDTO;
import com.naiterui.ehp.bs.patient.dto.evaluation.EfficacyFeedbackDTO;
import com.naiterui.ehp.bs.patient.dto.evaluation.SatisfactionEvaluationDTO;
import com.naiterui.ehp.bs.patient.service.IPatientDoctorService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Api(tags = "患者与医生相关业务接口API")
@RequestMapping("patient/doctor")
@RestController
public class PrivateChatGroupController {

    @Autowired
    private IPatientDoctorService patientDoctorService;

    @GetMapping("/private/chat-group")
    public CommonResponse<CreateGroupVO> getPrivateChatGroupInfo(Long ucDoctorId) {
        return CommonResponse.success(patientDoctorService.getPrivateChatGroupInfo(ucDoctorId));
    }

    @GetMapping("/getPatientGroupId")
    public Result<CreateGroupVO> getPatientGroupId(@RequestParam("groupType") Integer groupType,
                                            @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(patientDoctorService.getGroupIdByGroupTypeAndUcDoctorId(groupType, ucDoctorId, UserUtil.getUserId()));
    }

    /**
     * 提交疗效跟踪评价
     * @param dto
     * @return
     */
    @Deprecated
    @PostMapping("/private/pushEfficacyEvaluation")
    public CommonResponse<Boolean> pushEfficacyEvaluation(@RequestBody @Validated EfficacyEvaluationDTO dto) {
        return patientDoctorService.pushEfficacyEvaluation(dto);
    }

    /**
     * 提交疗效跟踪评价
     * @param dto
     * @return
     */
    @PostMapping("/private/pushEfficacyEvaluationNew")
    public CommonResponse<Boolean> pushEfficacyEvaluationNew(@RequestBody @Validated EfficacyEvaluationNewDTO dto) {
        return patientDoctorService.pushEfficacyEvaluationNew(dto);
    }

    /**
     * 提交疗效反馈评价
     * @param dto
     * @return
     */
    @PostMapping("/private/pushEfficacyFeedback")
    public CommonResponse<Boolean> pushEfficacyFeedback(@RequestBody @Validated EfficacyFeedbackDTO dto) {
        return patientDoctorService.pushEfficacyFeedback(dto);
    }

    /**
     * 提交满意度评价
     * @param dto
     * @return
     */
    @PostMapping("/private/pushSatisfactionEvaluation")
    public CommonResponse<Boolean> pushSatisfactionEvaluation(@RequestBody @Validated SatisfactionEvaluationDTO dto) {
        return patientDoctorService.pushSatisfactionEvaluation(dto);
    }
}
