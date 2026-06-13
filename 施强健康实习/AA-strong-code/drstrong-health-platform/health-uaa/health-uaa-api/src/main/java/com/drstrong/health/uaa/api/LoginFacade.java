package com.drstrong.health.uaa.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.constants.ServiceConstant;
import com.drstrong.health.uaa.dto.request.login.BatchLogoutRequest;
import com.drstrong.health.uaa.dto.response.login.InternalLoginResponse;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@ApiModel("登录API")
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "uaa/login")
public interface LoginFacade {
    @PostMapping(value = "/internal", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "内部登录", notes = "内部登录", httpMethod = "POST")
    Result<InternalLoginResponse> internal(@RequestParam("accountType") Integer accountType, @RequestParam("ucUserId") Long ucUserId);

    @PostMapping(value = "/internalLogout", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "内部登出", notes = "内部登出", httpMethod = "POST")
    Result<Void> internalLogout(@RequestHeader("env") String env, @RequestParam("accountType") Integer accountType, @RequestParam("tokenValue") String tokenValue);

    @PostMapping(value = "/internalLogoutById", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "内部登出", notes = "内部登出", httpMethod = "POST")
    Result<Void> internalLogoutById(@RequestParam("accountType") Integer accountType, @RequestParam("cmsId") Long cmsId);

    @PostMapping(value = "/logout", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "登出", notes = "登出", httpMethod = "POST")
    Result<Void> logout(@RequestParam("accountType") Integer accountType);

    @PostMapping(value = "/logout-by-id", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "根据用户中心ID登出", notes = "根据用户中心ID登出", httpMethod = "POST")
    Result<Void> logoutById(@RequestParam("accountType") Integer accountType, @RequestParam("ucUserId") Long ucUserId);

    @PostMapping(value = "/batch-logout-by-id", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "批量根据用户中心ID登出", notes = "根据用户中心ID登出", httpMethod = "POST")
    Result<Void> batchLogoutById(@RequestBody BatchLogoutRequest batchLogoutRequest);
}
