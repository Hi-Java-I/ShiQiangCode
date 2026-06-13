package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.register.*;
import com.drstrong.health.user.dto.response.UcUserResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/register")
//@FeignClient(name = ServiceConstant.SERVICE_NAME, url = "http://localhost:8889/user/register")
@Api(tags = "注册API")
public interface RegisterFacade {
    @PostMapping(path = "/mobile")
    @ApiOperation("根据手机号注册")
    Result<UcUserResponse> mobile(@RequestBody MobileRegisterRequest request);

    @PostMapping(path = "/wechat")
    @ApiOperation("根据微信注册")
    Result<UcUserResponse> wechat(@RequestBody WechatRegisterRequest request);

    @PostMapping(path = "/alipay")
    @ApiOperation("根据支付宝注册：当前只支持患者注册")
    Result<UcUserResponse> alipay(@RequestBody AliPayRegisterRequest request);

    @PostMapping(path = "/password")
    @ApiOperation("根据密码注册")
    Result<UcUserResponse> password(@RequestBody PasswordRegisterRequest request);

    @PostMapping(path = "/erp")
    @ApiOperation("erpId注册")
    Result<UcUserResponse> erp(@RequestBody ErpRegisterRequest request);


    @PostMapping(path = "/workOrderType")
    @ApiOperation("医助类型历史数据处理")
    boolean workOrderType();
}
