package com.naiterui.ehp.bs.patient.controller.ai;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.PatientLabelBaseInfoVo;
import com.naiterui.ehp.bs.patient.service.ai.AiPatientLabelService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author liuqiuyi
 * @date 2025/7/8 17:00
 */
@RestController
@RequestMapping("/ai/patient")
public class AiPatientLabelController {
    @Resource
    AiPatientLabelService aiPatientLabelService;

    @RequestMapping("/base-info")
    public Result<PatientLabelBaseInfoVo> queryBaseInfoById(Long ucDoctorId, Long ucPatientId) {
        return Result.success(aiPatientLabelService.queryBaseInfoById(ucDoctorId, ucPatientId));
    }
}
