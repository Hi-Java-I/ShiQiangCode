package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientCaseInfoRequest;
import com.drstrong.health.common.response.doctor.PatientCaseInfoVO;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.service.PatientCaseInfoService;
import com.naiterui.ehp.bs.doctor.vo.DealShareCaseVo;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @Author: zsy
 * @Date: 2025/5/19 10:55
 */
@RestController
@RequestMapping("/patientCaseInfo")
public class PatientCaseInfoController {

    @Resource
    private PatientCaseInfoService patientCaseInfoService;

    @PostMapping("/shareCase")
    @ApiOperation("分享保存病例")
    public Result<Void> shareCase(@RequestBody @Valid PatientCaseInfoRequest request) {
        request.setUcDoctorId(UserUtil.getUserId());
        patientCaseInfoService.shareCase(request);
        return Result.success();
    }

    @GetMapping("/getDetailById")
    @ApiOperation("获取分享病例详情")
    public Result<PatientCaseInfoVO> detailById(@RequestParam("id") Long id) {
        return Result.success(patientCaseInfoService.detailById(id));
    }
    @PostMapping("/whetherShareCase")
    @ApiOperation("判断是否分享过病例")
    public Result<Void> whetherShareCase(@RequestBody PatientCaseInfoRequest request) {
        patientCaseInfoService.whetherShareCase(request);
        return Result.success();
    }

    @PostMapping("/dealShareCase")
    @ApiOperation("处理分享病例")
    public Result<Void> dealShareCase(@RequestBody DealShareCaseVo request) {
        patientCaseInfoService.dealShareCase(request);
        return Result.success();
    }
}
