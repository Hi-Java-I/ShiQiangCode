package com.naiterui.ehp.bs.patient.controller;


import com.drstrong.health.common.dto.patient.*;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.patient.PatientProfileInfoVO;
import com.naiterui.ehp.bs.patient.service.IPatientProfileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;


@Api(tags = "就诊人")
@RestController
@RequestMapping("/patientProfile")
public class PatientProfileController {

    @Autowired
    private IPatientProfileService patientProfileService;

    @PostMapping("/add")
    @ApiOperation(value = "添加就诊人", httpMethod = "POST")
    public Result<Void> patientProfileAdd(@RequestBody @Valid PatientProfileCommonDTO dto) {
        dto.setRole(UserUtil.getRole()).setUserId(UserUtil.getUserId());
        patientProfileService.patientProfileAdd(dto);
        return Result.success();
    }

    @PostMapping("/update")
    @ApiOperation(value = "编辑就诊人", httpMethod = "POST")
    public Result<Void> patientProfileUpdate(@RequestBody @Valid PatientProfileCommonDTO dto) {
        dto.setRole(UserUtil.getRole()).setUserId(UserUtil.getUserId());
        patientProfileService.patientProfileUpdate(dto);
        return Result.success();
    }

    @PostMapping("/del")
    @ApiOperation(value = "删除就诊人", httpMethod = "POST")
    public Result<Void> patientProfileDel(@RequestBody @Valid PatientProfileDelDTO dto) {
        dto.setRole(UserUtil.getRole()).setUserId(UserUtil.getUserId());
        patientProfileService.patientProfileDel(dto);
        return Result.success();
    }

    @GetMapping("/detail")
    @ApiOperation(value = "就诊人详情", httpMethod = "GET")
    public Result<PatientProfileCommonVO> patientProfileDetail(@RequestParam ("patientProfileId") Long patientProfileId) {

        return Result.success(patientProfileService.patientProfileDetail(patientProfileId));
    }

    @PostMapping("/list")
    @ApiOperation(value = "就诊人列表", httpMethod = "POST")
    public Result<List<PatientProfileCommonVO>> patientProfileList(@RequestBody @Valid PatientProfileListDTO dto) {

        return Result.success(patientProfileService.patientProfileList(dto));
    }

    @PostMapping("/list/da")
    @ApiOperation(value = "健管端 就诊人列表 包含协同备注", httpMethod = "POST")
    public Result<List<PatientProfileInfoVO>> patientProfileListDa(@RequestBody @Valid PatientProfileListDaDTO dto) {

        return Result.success(patientProfileService.patientProfileListDa(dto));
    }

    @PostMapping("/listBusinessPatientProfile")
    @ApiOperation(value = "查询业务关联就诊人列表", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<List<PatientProfileCommonVO>> listBusinessPatientProfile(@RequestBody PatientProfileBusinessListDTO dto) {
        return Result.success(patientProfileService.listBusinessPatientProfile(dto));
    }

}
