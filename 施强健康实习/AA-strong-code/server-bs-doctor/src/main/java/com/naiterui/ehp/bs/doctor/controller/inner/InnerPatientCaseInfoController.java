package com.naiterui.ehp.bs.doctor.controller.inner;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientCaseInfoRequest;
import com.naiterui.ehp.bs.doctor.service.PatientCaseInfoService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Author: zsy
 * @Date: 2025/6/4 15:32
 */
@RestController
@RequestMapping("/inner/patientCaseInfo")
public class InnerPatientCaseInfoController {

    @Resource
    private PatientCaseInfoService patientCaseInfoService;

    @PostMapping("/updateGuidanceAdvice")
    @ApiOperation("保存指导意见")
    public Result<Void> updateGuidanceAdvice(@RequestBody PatientCaseInfoRequest request) {
        patientCaseInfoService.updateGuidanceAdvice(request);
        return Result.success();
    }

}