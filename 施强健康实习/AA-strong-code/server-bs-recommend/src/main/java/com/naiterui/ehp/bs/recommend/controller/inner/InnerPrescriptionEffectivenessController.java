package com.naiterui.ehp.bs.recommend.controller.inner;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;

import com.drstrong.health.common.request.PrescriptionEffectivenessRequest;
import com.drstrong.health.common.request.prescription.DetermineEffectivenessReq;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionEffectivenessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 *  处方有效性内部接口
 */
@Api(tags = "处方有效性内部接口")
@RestController
@Slf4j
@RequestMapping("/inner/recommend/prescription/effectiveness")
public class InnerPrescriptionEffectivenessController {

    @Autowired
    private IPrescriptionEffectivenessService prescriptionEffectivenessService;


    @PostMapping("/selectPrescriptionEffectivenessDTOByFollowUpPlanIdList")
    @ApiOperation(value = "通过用followId 查询判定结果", httpMethod = "POST")
    public Result<List<PrescriptionEffectivenessDTO>> selectPrescriptionEffectivenessDTOByFollowUpPlanIdList(@RequestBody List<Long> followUpPlanIdList) {
        log.info("invoke selectPrescriptionEffectivenessDTOByFollowUpPlanIdList prams:{}", JSONObject.toJSONString(followUpPlanIdList));
        return Result.success(prescriptionEffectivenessService.selectPrescriptionEffectivenessDTOByFollowUpPlanIdList(followUpPlanIdList));
    }

    @PostMapping("/selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest")
    @ApiOperation(value = "处方有效率相关查询", httpMethod = "POST")
    public Result<List<PrescriptionEffectivenessDTO>> selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(@RequestBody PrescriptionEffectivenessRequest request) {
        log.info("invoke selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest prams:{}", JSONObject.toJSONString(request));
        return Result.success(prescriptionEffectivenessService.selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(request));
    }

    @GetMapping("/checkDetermineEffectiveness")
    @ApiOperation(value = "根据随访ID判定其关联的所有处方是否存在", httpMethod = "GET")
    public Result<Boolean> checkDetermineEffectiveness(@RequestParam("followupPlanId") Long followupPlanId) {

        return Result.success(prescriptionEffectivenessService.checkDetermineEffectiveness(followupPlanId));
    }

    /**
     * 处方判定内部接口
     *
     * @param determineEffectivenessReq
     * @return
     */
    @PostMapping("/determineOrUpdateEffectiveness")
    @ApiOperation(value = "处方判定内部接口", httpMethod = "POST")
    public CommonResponse<Void> determineOrUpdateEffectiveness(@RequestBody DetermineEffectivenessReq determineEffectivenessReq) {
        return prescriptionEffectivenessService.determineEffectiveness(determineEffectivenessReq);
    }

    @PostMapping("/systemDetermining")
    @ApiOperation(value = "疗效反馈卡片推送校验", httpMethod = "POST")
    public CommonResponse<Boolean> checkPrescriptionEffectiveness(@RequestBody DetermineEffectivenessReq determineEffectivenessReq) {
        return CommonResponse.success(prescriptionEffectivenessService.checkPrescriptionEffectiveness(determineEffectivenessReq.getRecomId()));
    }

}
