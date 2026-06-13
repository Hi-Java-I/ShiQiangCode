package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.MedicalGroupDTO;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.service.source.ISourceService;
import io.swagger.annotations.ApiOperation;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 用户来源
 */
@Slf4j
@RestController
@RequestMapping("/user/source")
public class SourceController{


    @Resource
    private ISourceService sourceService;

    @ApiOperation("动态获取扫码信息")
    @RequestMapping("/dynamic/scan/info")
    public Result<Object> dynamicScanInfo(@RequestBody SourceCommonRequest sourceCommonRequest) {
        return Result.success(sourceService.dynamicScanInfo(sourceCommonRequest));
    }

}
