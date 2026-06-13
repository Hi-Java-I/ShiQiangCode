package com.drstrong.health.third.party.push.getui.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.service.IAuthService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/18 17:36
 */
@RestController
@RequestMapping("/inner/timedTask/auth/getui")
@Slf4j
public class GeTuiAuthController {
    @Resource(name = "geTuiAuthServiceImpl")
    private IAuthService geTuiAuthServiceImpl;

    @PostMapping("/getAccessToken")
    @ApiOperation(value = "获取token", httpMethod = "POST")
    Result<String> getAccessToken() {
        return Result.success(geTuiAuthServiceImpl.getAccessToken());
    }

    @PostMapping("/refreshToken")
    @ApiOperation(value = "刷新token", httpMethod = "POST")
    Result<String> refreshToken() {
        return Result.success(geTuiAuthServiceImpl.refreshToken());
    }
}
