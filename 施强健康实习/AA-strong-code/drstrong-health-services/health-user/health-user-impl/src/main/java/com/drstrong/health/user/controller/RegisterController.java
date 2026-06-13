package com.drstrong.health.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.RegisterFacade;
import com.drstrong.health.user.domain.register.Register;
import com.drstrong.health.user.dto.request.register.*;
import com.drstrong.health.user.dto.response.UcUserResponse;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.service.register.IRegisterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/register")
public class RegisterController implements RegisterFacade {
    @Autowired
    private IRegisterService registerService;

    @Override
    public Result<UcUserResponse> mobile(@RequestBody MobileRegisterRequest request) {
        return convertResult(registerService.silentRegisterByMobile(BeanUtil.toBean(request, Register.class)));
    }

    @Override
    public Result<UcUserResponse> wechat(@RequestBody WechatRegisterRequest request) {
        return convertResult(registerService.silentRegisterByWechat(BeanUtil.toBean(request, Register.class)));
    }

    @Override
    public Result<UcUserResponse> alipay(AliPayRegisterRequest request) {
        return convertResult(registerService.silentRegisterAliPay(BeanUtil.toBean(request, Register.class)));
    }

    @Override
    public Result<UcUserResponse> password(PasswordRegisterRequest request) {
        return convertResult(registerService.registerByPassword(BeanUtil.toBean(request, Register.class)));
    }

    @Override
    public Result<UcUserResponse> erp(ErpRegisterRequest request) {
        return convertResult(registerService.registerByErp(BeanUtil.toBean(request, Register.class)));
    }

    @Override
    public boolean workOrderType() {
        return registerService.workOrderType();
    }

    public Result<UcUserResponse> convertResult(Result<UcUserEntity> result) {
        if (null != result) {
            return Result.of(BeanUtil.toBean(result.getData(), UcUserResponse.class), result.getCode(), result.getMsg(), result.isSuccess());
        } else {
            return Result.success();
        }
    }
}
