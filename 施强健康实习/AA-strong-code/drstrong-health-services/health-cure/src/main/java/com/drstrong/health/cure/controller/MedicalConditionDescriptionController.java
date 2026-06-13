package com.drstrong.health.cure.controller;


import com.drstrong.health.common.dto.MedicalConditionDescriptionDTO;
import com.drstrong.health.common.enums.MedicalConditionDescriptionBussinessTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.service.IMedicalConditionDescriptionService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * <p>
 * 病情描述 前端控制器
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-10-31
 */
@RestController
@RequestMapping("/medicalConditionDescription")
public class MedicalConditionDescriptionController {

    @Resource
    private IMedicalConditionDescriptionService conditionDescriptionService;

    @PostMapping("/submit")
    @ApiOperation(value = "提交病情描述", httpMethod = "POST")
    public Result<Void> submitMedicalConsultation(@RequestBody MedicalConditionDescriptionDTO dto) {
        Long ucPatientId = UserUtil.getUserId();
        dto.setUcPatientId(ucPatientId);
        dto.setBusinessType(MedicalConditionDescriptionBussinessTypeEnum.GRAPHIC_CONSULTATION.getValue());
        conditionDescriptionService.submitMedicalConsultation(dto);
        return Result.success();
    }
}

