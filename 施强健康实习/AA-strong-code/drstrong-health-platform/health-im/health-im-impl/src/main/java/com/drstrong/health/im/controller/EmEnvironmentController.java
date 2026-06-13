package com.drstrong.health.im.controller;

import com.drstrong.health.common.model.CommonResponse;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "环信环境")
@RequestMapping("/im/environment")
@RestController
public class EmEnvironmentController {
    @Value("${im.easemob.appkey}")
    private String appKey;

    @GetMapping("/app-key")
    public CommonResponse<String> getAppKey() {
        return CommonResponse.success(appKey);
    }
}
