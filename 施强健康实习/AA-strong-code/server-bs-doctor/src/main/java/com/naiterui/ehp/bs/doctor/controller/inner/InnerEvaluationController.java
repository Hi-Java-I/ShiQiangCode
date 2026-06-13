package com.naiterui.ehp.bs.doctor.controller.inner;

import com.drstrong.health.common.dto.evaluation.SynthesisedEvaluationDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.SynthesisedEvaluationRequest;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.service.IDrSynthesisedEvaluationService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


/**
 * @author zzw
 */
@Slf4j
@RequestMapping("inner/doctor/synthesised/evaluation")
@RestController
public class InnerEvaluationController {

    @Autowired
    private IDrSynthesisedEvaluationService evaluationService;

    /**
     * 医生综合评价分页列表
     *
     * @param request
     * @return
     * @throws BusinessException
     */
    @PostMapping("/getEvaluationList")
    public PageResult<SynthesisedEvaluationVO> getEvaluationList(@RequestBody SynthesisedEvaluationRequest request) throws BusinessException {
        PageResult<SynthesisedEvaluationVO> evaluationList = evaluationService.getEvaluationList(request);
        return evaluationList;
    }


    /**
     * 添加评价记录
     *
     * @param evaluationDTO
     * @return
     * @throws BusinessException
     */
    @PostMapping("/addEvaluation")
    public CommonResponse<Boolean> addEvaluation(@RequestBody @Valid SynthesisedEvaluationDTO evaluationDTO) throws BusinessException {
        return CommonResponse.success(evaluationService.addEvaluation(evaluationDTO));
    }
}
