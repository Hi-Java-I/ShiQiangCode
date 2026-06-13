package com.naiterui.ehp.bs.cms.modules.patient.bannerInfo;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientBannerInfoReq;
import com.drstrong.health.common.request.SavePatientBannerInfoReq;
import com.drstrong.health.common.response.PatientBannerInfoVO;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.cms.modules.patient.feign.BannerInfoFeignClient;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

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
    private BannerInfoFeignClient bannerInfoFeignClient;

    @ApiOperation("保存/更新")
    @PostMapping("saveOrUpdate")
    @PreAuthorize("hasPermission(authenticated,'cms:bannerInfo:saveOrUpdate')")
    public Result<Void> saveOrUpdateBannerInfo(@RequestBody @Valid SavePatientBannerInfoReq savePatientBannerInfoReq) {
        savePatientBannerInfoReq.setOperateUcId(UserUtil.getUserId());
        bannerInfoFeignClient.saveOrUpdateBannerInfo(savePatientBannerInfoReq);
        return Result.success();
    }

    @ApiOperation("详情")
    @GetMapping("detail")
    @PreAuthorize("hasPermission(authenticated,'cms:bannerInfo:detail')")
    public Result<PatientBannerInfoVO> detail(@RequestParam("id") Long id) {
        return bannerInfoFeignClient.detail(id);
    }

    @ApiOperation("分页查询")
    @PostMapping("pageQuery")
    @PreAuthorize("hasPermission(authenticated,'cms:bannerInfo:pageQuery')")
    public Result<PageResult<PatientBannerInfoVO>> pageQueryBannerInfo(@RequestBody PatientBannerInfoReq patientBannerInfoReq) {
        return bannerInfoFeignClient.pageQueryBannerInfo(patientBannerInfoReq);
    }
}
