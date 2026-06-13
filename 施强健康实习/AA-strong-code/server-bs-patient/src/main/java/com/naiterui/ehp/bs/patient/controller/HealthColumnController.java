package com.naiterui.ehp.bs.patient.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.SavePatientHealthColumnReq;
import com.drstrong.health.common.vo.PatientHealthColumnVO;
import com.naiterui.ehp.bs.patient.service.HealthColumnService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangpeng
 * @description HealthColumnController
 * @since 2025/8/6
 */
@Slf4j
@RestController
@RequestMapping("/healthColumn")
public class HealthColumnController {

    @Resource
    private HealthColumnService healthColumnService;

    @ApiOperation("批量保存")
    @PostMapping("batchSave")
    public Result<Void> batchSave(@RequestBody List<SavePatientHealthColumnReq> savePatientHealthColumnReqList) {
        healthColumnService.batchSave(savePatientHealthColumnReqList);
        return Result.success();
    }

    @ApiOperation("患者工作台首页轮播列表")
    @GetMapping("workbench/carousel/list")
    public Result<List<PatientHealthColumnVO>> carouselList(@RequestParam(value = "ucUserId",required = false) Long ucUserId) {
        return Result.success(healthColumnService.carouselList(ucUserId));
    }

}
