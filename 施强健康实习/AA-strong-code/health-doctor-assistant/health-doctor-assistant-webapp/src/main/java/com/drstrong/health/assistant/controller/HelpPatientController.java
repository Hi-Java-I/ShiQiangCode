package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.request.HelpPatientStartConsultRequest;
import com.drstrong.health.assistant.model.request.PushDoctorsCardsRequest;
import com.drstrong.health.assistant.model.request.PushEfficacyTrackingRequest;
import com.drstrong.health.assistant.model.request.RecommendDoctorSearchTraceRecordReq;
import com.drstrong.health.assistant.model.response.GuideDoctorDetailVO;
import com.drstrong.health.assistant.service.IHelpPatientService;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * @author liping
 * @since 2022/6/8
 */
@RestController
@RequestMapping("/HelpPatient")
@Api(tags = "导诊导医")
public class HelpPatientController {

    @Autowired
    private IHelpPatientService helpPatientService;

    @GetMapping("/popWindowsConfig")
    @ApiOperation(value = "帮助患者发起问诊")
    public Result<Boolean> getPopWindowsConfig() {
        return Result.success(helpPatientService.getPopWindowsConfig());
    }

    @PostMapping("/startConsult")
    @ApiOperation(value = "帮助患者发起问诊")
    public Result<Void> startConsult(@RequestBody @Valid HelpPatientStartConsultRequest request) {
        request.setUcAssistantId(UserUtil.getUserId());
        return helpPatientService.startConsult(request);
    }

    @PostMapping("/pushDoctorsCard")
    @ApiOperation(value = "推荐医生名片给患者")
    public Result<Void> pushDoctorsCard(@RequestBody @Valid PushDoctorsCardsRequest request) {
        request.setUcAssistantId(UserUtil.getUserId());
        return helpPatientService.pushDoctorsCard(request);
    }

    @PostMapping("/pushEfficacyTrackingMsg")
    @ApiOperation(value = "推送疗效跟踪卡片消息")
    public Result<Void> pushEfficacyTracking(@RequestBody @Valid PushEfficacyTrackingRequest request) {
        request.setUcAssistantId(UserUtil.getUserId());
        return helpPatientService.pushEfficacyTracking(request);
    }

    @GetMapping("/detail")
    @ApiOperation(value = "推荐医生详情")
    public Result<GuideDoctorDetailVO> doctorDetail(@RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(helpPatientService.doctorDetail(ucDoctorId));
    }

    @PostMapping("/recommendDoctorSearch/traceRecord")
    @ApiOperation(value = "推荐医生埋点记录")
    public Result<Void> recommendDoctorSearchTraceRecord(@RequestBody RecommendDoctorSearchTraceRecordReq request) {
        helpPatientService.recommendDoctorSearchTraceRecord(request);
        return Result.success();
    }

}
