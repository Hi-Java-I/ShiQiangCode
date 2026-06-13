package com.drstrong.health.cure.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.DoctorConsultationFeeConfigRequest;
import com.drstrong.health.cure.service.IDoctorConsultationFeeConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author liuqiuyi
 * @date 2025/8/19 17:47
 */
@RestController
@RequestMapping("/cure/doctor-fee-config")
@Api(tags = "医生诊疗费配置管理")
public class DoctorConsultationFeeConfigController {

    @Resource
    private IDoctorConsultationFeeConfigService doctorConsultationFeeConfigService;

    @PostMapping("/save-or-update")
    @ApiOperation("保存医生诊疗费配置")
    public Result<Void> saveOrUpdateFeeConfig(@RequestBody @Valid DoctorConsultationFeeConfigRequest doctorConsultationFeeConfigRequest) {
        doctorConsultationFeeConfigService.saveOrUpdateFeeConfig(doctorConsultationFeeConfigRequest);
        return Result.success();
    }
}
