package com.drstrong.health.uaa.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.IPUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.uaa.domain.login.Login;
import com.drstrong.health.uaa.domain.login.LoginResult;
import com.drstrong.health.uaa.dto.request.login.*;
import com.drstrong.health.uaa.dto.response.login.InternalLoginResponse;
import com.drstrong.health.uaa.dto.response.login.LoginResultResponse;
import com.drstrong.health.uaa.enumeration.LoginTypeEnum;
import com.drstrong.health.uaa.service.login.IInternalLoginService;
import com.drstrong.health.uaa.service.login.LoginFactory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Optional;

@RestController
@RequestMapping("/uaa/login")
@Api(tags = "登录接口")
@Slf4j
public class LoginController {
    @Autowired
    private LoginFactory loginFactory;

    @Autowired
    private IInternalLoginService iInternalLoginService;

    @PostMapping("/password")
    @ApiOperation(value = "密码登录", notes = "密码登录", httpMethod = "POST")
    public Result<LoginResultResponse> password(HttpServletRequest httpServletRequest, @RequestBody PasswordLoginRequest request) {
        Login login = BeanUtil.toBean(request, Login.class);
        initLogin(httpServletRequest, login, LoginTypeEnum.PASSWORD);
        Result<LoginResult> result = loginFactory.getServiceByAccountType(request.getAccountType()).byPassword(login);
        return convertResult(result, request.getAccountType());
    }


    @PostMapping("/mutual/recognition")
    @ApiOperation(value = "登录互认", notes = "登录互认", httpMethod = "POST")
    public Result<LoginResultResponse> mutualRecognition(@RequestParam("token") String token, @RequestParam("platformType") Integer platformType) {
        return Result.success(iInternalLoginService.mutualRecognition(token, platformType));
    }


    @PostMapping("/mobile")
    @ApiOperation(value = "手机登录", notes = "手机登录", httpMethod = "POST")
    public Result<LoginResultResponse> mobile(HttpServletRequest httpServletRequest, MobileLoginRequest request) {
        Login login = BeanUtil.toBean(request, Login.class);
        initLogin(httpServletRequest, login, LoginTypeEnum.MOBILE);
        Result<LoginResult> result = loginFactory.getServiceByAccountType(login.getAccountType()).byMobile(login);
        return convertResult(result, request.getAccountType());
    }

    @PostMapping("/wechat/authorization")
    @ApiOperation(value = "微信授权登录", notes = "微信授权登录", httpMethod = "POST")
    public Result<LoginResultResponse> weChatAuthorization(HttpServletRequest httpServletRequest, WeChatAuthLoginRequest request) {
        Login login = BeanUtil.toBean(request, Login.class);
        initLogin(httpServletRequest, login, LoginTypeEnum.WECHAT);
        Result<LoginResult> result = loginFactory.getServiceByAccountType(login.getAccountType()).byWeChatAuth(login);
        return convertResult(result, request.getAccountType());
    }

    @PostMapping("/wechat/bind/phone")
    @ApiOperation(value = "微信授权登录绑定手机", notes = "微信授权登录绑定手机", httpMethod = "POST")
    public Result<LoginResultResponse> weChatBindPhone(HttpServletRequest httpServletRequest, WeChatBindLoginRequest request) {
        Login login = BeanUtil.toBean(request, Login.class);
        initLogin(httpServletRequest, login, LoginTypeEnum.WECHAT);
        Result<LoginResult> result = loginFactory.getServiceByAccountType(login.getAccountType()).byWeChatBind(login);
        return convertResult(result, request.getAccountType());
    }

    @PostMapping("/wechat/mobile")
    @ApiOperation(value = "微信手机登录", notes = "微信手机登录", httpMethod = "POST")
    public Result<LoginResultResponse> weChatMobile(HttpServletRequest httpServletRequest, WeChatMobileLoginRequest request) {
        Login login = BeanUtil.toBean(request, Login.class);
        initLogin(httpServletRequest, login, LoginTypeEnum.WECHAT);
        Result<LoginResult> result = loginFactory.getServiceByAccountType(login.getAccountType()).byWeChatMobile(login);
        return convertResult(result, request.getAccountType());
    }

    @PostMapping("/alipay/mobile")
    @ApiOperation(value = "支付宝手机登录", notes = "支付宝手机登录", httpMethod = "POST")
    public Result<LoginResultResponse> aliPayMobile(HttpServletRequest httpServletRequest, @RequestBody AliPayMobileLoginRequest request) {
        log.info("/alipay/mobile aliPayMobile request param: request={}, httpServletRequest={}", request, httpServletRequest);
        Login login = BeanUtil.toBean(request, Login.class);
        initLogin(httpServletRequest, login, LoginTypeEnum.ALIPAY);
        Result<LoginResult> result = loginFactory.getServiceByAccountType(login.getAccountType()).byAliPayMobile(login);
        return convertResult(result, request.getAccountType());
    }

    @PostMapping("/logout")
    @ApiOperation(value = "登出", notes = "登出", httpMethod = "POST")
    public Result<Void> logout(@RequestParam("accountType") Integer accountType) {
        return loginFactory.getServiceByAccountType(accountType).logout();
    }

    @PostMapping("/logout-by-id")
    @ApiOperation(value = "根据用户中心ID登出", notes = "根据用户中心ID登出", httpMethod = "POST")
    public Result<Void> logoutById(@RequestParam("accountType") Integer accountType, @RequestParam("ucUserId") Long ucUserId) {
        return loginFactory.getServiceByAccountType(accountType).logoutByLoginId(ucUserId);
    }

    @PostMapping("/batch-logout-by-id")
    @ApiOperation(value = "批量根据用户中心ID登出", notes = "根据用户中心ID登出", httpMethod = "POST")
    public Result<Void> batchLogoutById(@RequestBody BatchLogoutRequest batchLogoutRequest) {
        if (null == batchLogoutRequest) {
            return Result.success();
        }
        return loginFactory.getServiceByAccountType(batchLogoutRequest.getAccountType()).batchLogoutByLoginId(batchLogoutRequest.getUcUserIds());
    }

    /**
     * 由于医生和医助的用户登录注册还未重构，临时处理逻辑，后续删除
     *
     * @param accountType
     * @return
     */
    @PostMapping("/internal")
    @ApiOperation(value = "内部登录", notes = "内部登录", httpMethod = "POST")
    public Result<InternalLoginResponse> internal(HttpServletRequest request, @RequestParam("accountType") Integer accountType, @RequestParam("ucUserId") Long ucUserId) {
        Result<InternalLoginResponse> result = Result.success();
        String token = iInternalLoginService.login(request.getRemoteAddr(), accountType, ucUserId);
        return result.data(new InternalLoginResponse(token, ucUserId, UserUtil.getEmUserId(ucUserId, accountType)));
    }

    @PostMapping("/internalLogout")
    @ApiOperation(value = "内部登出", notes = "内部登出", httpMethod = "POST")
    public Result<Void> internalLogout(HttpServletRequest request, @RequestHeader("env") String env, @RequestParam("accountType") Integer accountType, @RequestParam("tokenValue") String tokenValue) {
        iInternalLoginService.internalLogout(request.getRemoteAddr(), accountType, tokenValue);
        return Result.success();
    }

    @PostMapping("/internalLogoutById")
    @ApiOperation(value = "内部登出", notes = "内部登出", httpMethod = "POST")
    public Result<Void> internalLogoutById(HttpServletRequest request, @RequestParam("accountType") Integer accountType, @RequestParam("cmsId") Long cmsId) {
        iInternalLoginService.internalLogoutById(request.getRemoteAddr(), accountType, cmsId);
        return Result.success();
    }

    // 因小程序版本和V2.1.9环信同账号问题解决，ios已经提审，规定这礼拜上线，因此在不改动IOS代码的前提下，后端尽量兼容客户端。。。。。因此环信ID和用户中心ID取名会有歧义。。
    private Result<LoginResultResponse> convertResult(Result<LoginResult> result, Integer accountType) {
        LoginResultResponse loginResultResponse = BeanUtil.toBean(result.getData(), LoginResultResponse.class);
        if (null != loginResultResponse) {
            loginResultResponse.setUserId(UserUtil.getEmUserId(loginResultResponse.getUcUserId(), accountType));
        }
        return Result.of(loginResultResponse, result.getCode(), result.getMsg(), result.isSuccess());
    }

    private void initLogin(HttpServletRequest httpServletRequest, Login login, LoginTypeEnum typeEnum) {
        login.setPlatformType(Optional.ofNullable(httpServletRequest).map(x -> x.getHeader(GlobalConstant.PLATFORM_HEADER)).map(Integer::parseInt).orElse(null));
        login.setModel(Optional.ofNullable(httpServletRequest).map(x -> x.getHeader(GlobalConstant.MODEL_HEADER)).orElse(CharSequenceUtil.EMPTY));
        login.setLoginType(typeEnum.getValue());
        if (null != httpServletRequest) {
            login.setIp(IPUtil.getIp(httpServletRequest));
        }
    }
}
