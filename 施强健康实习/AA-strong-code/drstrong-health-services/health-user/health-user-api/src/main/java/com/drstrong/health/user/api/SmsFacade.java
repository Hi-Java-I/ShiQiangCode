package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/sms")
@Api(tags = "短信API")
public interface SmsFacade {
    @ApiOperation(value = "获取短信缓存", notes = "发送短信", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "cacheKey", value = "缓存的Key值", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "mobile", value = "手机号", required = true, dataType = "string", paramType = "query")})
    @PostMapping(value = "/get-code")
    Result<String> getCode(@RequestParam("mobile") String mobile, @RequestParam("cacheKey") String cacheKey);
}
