package com.drstrong.health.assistant.controller;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.assistant.feign.IDoctorFeignClient;
import com.drstrong.health.common.dto.evaluation.SynthesisedEvaluationDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.SynthesisedEvaluationRequest;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;


/**
 * <p>
 * 医生评价相关
 * </p>
 *
 * @author zzw
 * @since 2023-10-20
 */
@RestController
@RequestMapping("/synthesisedEvaluation")
@Api(tags = "医生评价相关")
public class DoctorEvaluationController {

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @PostMapping("/addEvaluation")
    @ApiOperation(value = "添加评价")
    public CommonResponse<Boolean> addEvaluation(@RequestBody @Valid SynthesisedEvaluationDTO evaluationDTO) throws BusinessException {
        evaluationDTO.fillParam();
        return doctorFeignClient.addEvaluation(evaluationDTO);
    }

    @PostMapping(value = "/getEvaluationList")
    @ApiOperation("综合评价分页类表")
    public CommonResponse<PageResult<SynthesisedEvaluationVO>> getEvaluationList(@RequestBody SynthesisedEvaluationRequest request) throws BusinessException {
        if (ObjectUtil.isNull(request.getUcDoctorId())) {
            throw new BusinessException("ucDoctorId不能为空");
        }
        PageResult<SynthesisedEvaluationVO> evaluationList = doctorFeignClient.getEvaluationList(request);
        return CommonResponse.success(evaluationList);
    }
}
