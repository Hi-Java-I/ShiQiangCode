package com.naiterui.ehp.bs.cms.modules.patient.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientBannerInfoReq;
import com.drstrong.health.common.request.SavePatientBannerInfoReq;
import com.drstrong.health.common.response.PatientBannerInfoVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;

/**
 * @author huangpeng
 * @description BannerInfoFeignClient
 * @since 2025/8/5
 */
@FeignClient(name = ServiceNameConstants.PATIENT)
public interface BannerInfoFeignClient {


    @ApiOperation("保存/更新")
    @PostMapping("bannerInfo/saveOrUpdate")
    Result<Void> saveOrUpdateBannerInfo(@RequestBody @Valid SavePatientBannerInfoReq savePatientBannerInfoReq);

    @ApiOperation("详情")
    @GetMapping("bannerInfo/detail")
    Result<PatientBannerInfoVO> detail(@RequestParam("id") Long id);

    @ApiOperation("分页查询")
    @PostMapping("bannerInfo/pageQuery")
    Result<PageResult<PatientBannerInfoVO>> pageQueryBannerInfo(@RequestBody PatientBannerInfoReq patientBannerInfoReq);
}
