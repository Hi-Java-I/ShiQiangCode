package com.naiterui.ehp.bs.cms.modules.bigData.controller;

import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.bigData.request.DataAnalyseEffectivenessRequest;
import com.naiterui.ehp.bs.cms.modules.bigData.response.RecomDiagEffectDayStatResponse;
import com.naiterui.ehp.bs.cms.modules.bigData.response.RecomSkuEffectDayStatResponse;
import com.naiterui.ehp.bs.cms.modules.bigData.service.BigDataService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.drstrong.health.common.model.Result;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Slf4j
@Validated
@Api(tags = "大数据统计-处方有效率")
@RestController
@RequestMapping("data-analyse/effectiveness")
public class DataAnalyseEffectivenessController {

    @Resource
    private BigDataService bigDataService;

    @ApiOperation("疗效统计报表-分页")
    @PostMapping("/recom-diag-effect-day-stat/page")
    public Result<PageResult<RecomDiagEffectDayStatResponse>> recomDiagEffectDayStatPage(@RequestBody DataAnalyseEffectivenessRequest request) {
        return Result.success(bigDataService.recomDiagEffectDayStatPage(request));
    }

    @ApiOperation("疗效统计报表-导出")
    @PostMapping("/recom-diag-effect-day-stat/export")
    public void recomDiagEffectDayStatExport(@RequestBody DataAnalyseEffectivenessRequest request
            , HttpServletRequest httpServletRequest, HttpServletResponse response) {
        bigDataService.recomDiagEffectDayStatExport(request,httpServletRequest,response);
    }

    @ApiOperation("药品判定数-分页")
    @PostMapping("/recom-sku-effect-day-stat/page")
    public Result<PageResult<RecomSkuEffectDayStatResponse>> RecomSkuEffectDayStatPage(@RequestBody DataAnalyseEffectivenessRequest request) {
        return Result.success(bigDataService.RecomSkuEffectDayStatPage(request));
    }

    @ApiOperation("药品判定数-导出")
    @PostMapping("/recom-sku-effect-day-stat/export")
    public void RecomSkuEffectDayStatExport(@RequestBody DataAnalyseEffectivenessRequest request
            , HttpServletRequest httpServletRequest, HttpServletResponse response) {
        bigDataService.RecomSkuEffectDayStatExport(request,httpServletRequest,response);
    }

}
