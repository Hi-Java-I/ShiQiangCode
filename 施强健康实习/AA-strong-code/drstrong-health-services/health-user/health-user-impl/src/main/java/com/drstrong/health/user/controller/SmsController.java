package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.cache.SmsCodeCacheManager;
import com.drstrong.health.user.service.sms.SmsFactory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 短信接口
 */
@RestController
@RequestMapping("/user/sms")
@Slf4j
@Api("短信验证码相关接口")
public class SmsController {

    @Autowired
    private SmsFactory smsFactory;

    @Autowired
    private SmsCodeCacheManager smsCodeCacheManager;

    @ApiOperation(value = "发送短信", notes = "发送短信", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "mobile", value = "手机号", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "actionType", value = "请求类型((1/登录, 2/注销, 3/绑定手机 4/注册TCCC)",
                    allowableValues = "1", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "t", value = "签名时间戳", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "accountType", value = "账户类型 1 患者 2 医生 3 销售", required = true, dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "sign", value = "签名", required = true, dataType = "string", paramType = "query"),})
    @PostMapping(value = "/send")
    @ResponseBody
    public Result<Void> send(String mobile, Integer actionType, Integer accountType, Long t, String sign) {
        return smsFactory.getService(accountType).sendCode(mobile, actionType, t, sign);
    }


    @ApiOperation(value = "获取短信缓存", notes = "发送短信", httpMethod = "POST")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "cacheKey", value = "缓存的Key值", required = true, dataType = "string", paramType = "query"),
        @ApiImplicitParam(name = "mobile", value = "手机号", required = true, dataType = "string", paramType = "query")})
    @PostMapping(value = "/get-code")
    @ResponseBody
    public Result<String> getCode(String mobile, String cacheKey) {
        Result<String> result = Result.success();
        return result.data(smsCodeCacheManager.getSmsCode(mobile, cacheKey));
    }
}
