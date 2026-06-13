package com.drstrong.health.uaa.controller;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.dto.response.captcha.CaptchaResponse;
import com.drstrong.health.uaa.service.captcha.ICaptchaService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/captcha")
@Api(tags = "验证码接口")
@Slf4j
public class CaptchaController {
    @Resource
    private ICaptchaService captchaService;

    @GetMapping("/get")
    @ApiOperation(value = "获取验证码", notes = "获取验证码", httpMethod = "GET")
    public Result<CaptchaResponse> getCaptcha() {
        return Result.success(BeanUtil.toBean(captchaService.getCaptcha(), CaptchaResponse.class));
    }
}
