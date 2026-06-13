package com.drstrong.health.im.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.domain.dto.PushConfigDTO;
import com.drstrong.health.im.domain.vo.PushConfigVO;
import com.drstrong.health.im.service.IPushConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Api(tags = "推送及免打扰设置")
@RequestMapping("/im/pushConfig")
@RestController
public class PushConfigController {

    @Autowired
    private IPushConfigService pushConfigService;

    @GetMapping(value = "/detail")
    @ApiOperation("获取推送及免打扰设置详情")
    public CommonResponse<PushConfigVO> pushConfigDetail () {
        return CommonResponse.success(pushConfigService.pushConfigDetail());
    }

    @PostMapping(value = "/setPushSwitch")
    @ApiOperation(value = "设置接收新消息通知")
    public CommonResponse<Boolean> setPushSwitch(@RequestBody PushConfigDTO pushConfigDTO){
        return CommonResponse.success(pushConfigService.setPushSwitch(pushConfigDTO));
    }

    @GetMapping(value = "/getPushSwitch")
    @ApiOperation(value = "获取接收新消息通知")
    public CommonResponse<Boolean> getPushSwitch(@RequestParam("doctorUcId") Long doctorUcId, @RequestParam("role") Integer role) {
        return CommonResponse.success(pushConfigService.getPushSwitch(doctorUcId, role));
    }

    @PostMapping(value = "/setNoDisturbing")
    @ApiOperation(value = "设置免打扰通知")
    public CommonResponse<Boolean> setNoDisturbing(@RequestBody @Valid PushConfigDTO pushConfigDTO){
        return CommonResponse.success(pushConfigService.setNoDisturbing(pushConfigDTO));
    }

    @GetMapping(value = "/detail/em")
    @ApiOperation(value = "环信获取推送及免打扰设置详情")
    public CommonResponse<String> pushConfigDetailEm(){
        return CommonResponse.success(pushConfigService.pushConfigDetailEm());
    }

}
