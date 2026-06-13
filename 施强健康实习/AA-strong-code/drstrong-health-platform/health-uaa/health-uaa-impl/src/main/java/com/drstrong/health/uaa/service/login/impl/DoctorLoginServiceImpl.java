package com.drstrong.health.uaa.service.login.impl;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.satoken.at.StpDoctorUtil;
import com.drstrong.health.uaa.domain.login.Login;
import com.drstrong.health.uaa.domain.login.LoginResult;
import com.drstrong.health.uaa.service.login.ILoginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class DoctorLoginServiceImpl implements ILoginService {
    @Override
    public Result<LoginResult> byPassword(Login login) {
        return ILoginService.super.byPassword(login);
    }

    @Override
    public Result<LoginResult> byMobile(Login login) {
        return ILoginService.super.byMobile(login);
    }

    @Override
    public Result<Void> logout() {
        StpDoctorUtil.logout();
        return Result.success();
    }

    @Override
    public Result<Void> logoutByLoginId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowParameterException("ucUserId不能为空");
        StpDoctorUtil.logoutByLoginId(ucUserId);
        return Result.success();
    }

    @Override
    public Result<Void> batchLogoutByLoginId(List<Long> ucUserIds) {
        if (CollUtil.isNotEmpty(ucUserIds)) {
            ucUserIds.forEach(StpDoctorUtil::logoutByLoginId);
        }
        return Result.success();
    }
}
