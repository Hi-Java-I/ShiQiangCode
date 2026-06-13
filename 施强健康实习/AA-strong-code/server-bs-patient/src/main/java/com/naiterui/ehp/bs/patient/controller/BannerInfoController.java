package com.naiterui.ehp.bs.patient.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientBannerInfoReq;
import com.drstrong.health.common.request.SavePatientBannerInfoReq;
import com.drstrong.health.common.response.PatientBannerInfoVO;
import com.naiterui.ehp.bs.patient.service.BannerInfoService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author huangpeng
 * @description BannerInfoController
 * @since 2025/8/5
 */
@Slf4j
@RestController
@RequestMapping("/bannerInfo")
public class BannerInfoController {

    @Resource
    private BannerInfoService bannerInfoService;

    @ApiOperation("保存/更新")
    @PostMapping("saveOrUpdate")
    public Result<Void> saveOrUpdateBannerInfo(@RequestBody @Valid SavePatientBannerInfoReq savePatientBannerInfoReq) {
        bannerInfoService.saveOrUpdateBannerInfo(savePatientBannerInfoReq);
        return Result.success();
    }

    @ApiOperation("详情")
    @GetMapping("detail")
    public Result<PatientBannerInfoVO> detail(@RequestParam("id") Long id) {
        return Result.success(bannerInfoService.detail(id));
    }

    @ApiOperation("分页查询")
    @PostMapping("pageQuery")
    public Result<PageResult<PatientBannerInfoVO>> pageQueryBannerInfo(@RequestBody PatientBannerInfoReq patientBannerInfoReq) {
        return Result.success(bannerInfoService.pageQueryBannerInfo(patientBannerInfoReq));
    }

    @ApiOperation("患者工作台首页轮播列表")
    @PostMapping("workbench/carousel/list")
    public Result<List<PatientBannerInfoVO>> carouselList() {
        return Result.success(bannerInfoService.carouselList());
    }

}
