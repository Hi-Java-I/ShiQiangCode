package com.drstrong.health.uaa.service.login.impl;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.satoken.at.StpCooperativeHospitalUtil;
import com.drstrong.health.uaa.cache.CaptchaCacheManager;
import com.drstrong.health.uaa.cache.LoginFailCacheManager;
import com.drstrong.health.uaa.domain.ChCooperativeHospital;
import com.drstrong.health.uaa.domain.UcUser;
import com.drstrong.health.uaa.domain.login.Login;
import com.drstrong.health.uaa.domain.login.LoginResult;
import com.drstrong.health.uaa.enumeration.ServerErrorCodeEnum;
import com.drstrong.health.uaa.properties.UaaProperties;
import com.drstrong.health.uaa.service.IChCooperativeHospitalService;
import com.drstrong.health.uaa.service.IUcLoginInfoService;
import com.drstrong.health.uaa.service.IUcUserService;
import com.drstrong.health.uaa.service.login.ILoginService;
import com.drstrong.health.uaa.service.login.base.BaseLoginFactory;
import com.drstrong.health.uaa.utils.AccountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class CooperativeHospitalLoginServiceImpl implements ILoginService {
    @Resource
    private IUcUserService ucUserService;

    @Resource
    private IUcLoginInfoService ucLoginInfoService;

    @Resource
    private IChCooperativeHospitalService chCooperativeHospitalService;

    @Resource
    private BaseLoginFactory baseLoginFactory;

    @Resource
    private CaptchaCacheManager captchaCacheManager;

    @Resource
    private LoginFailCacheManager loginFailCacheManager;

    @Resource
    private UaaProperties uaaProperties;

    @Override
    public Result<LoginResult> byPassword(Login login) {
        Result<Void> process = baseLoginFactory.getServiceByLoginType(login.getLoginType()).process(login);
        if (Boolean.FALSE.equals(process.isSuccess())) {
            return Result.failed(process.getMsg());
        }

        ChCooperativeHospital chCooperativeHospital = chCooperativeHospitalService.selectByUserName(login.getUserName());
        Ensure.that(chCooperativeHospital).isNotNull().orThrowBusinessException(ServerErrorCodeEnum.ACCOUNT_NOT_EXISTS);

        UcUser ucUser = ucUserService.selectById(chCooperativeHospital.getUcUserId());
        // 校验账是否存在
        validateExists(chCooperativeHospital, ucUser);

        // 校验是否禁用
        AccountUtil.validateDisable(ucUser.getAccountStatus());
        AccountUtil.validateDisable(chCooperativeHospital.getAccountStatus());

        // 校验验证码
        Ensure.that(captchaCacheManager.verify(login.getCaptchaUuId(), login.getCaptcha())).isTrue().orThrowBusinessException(ServerErrorCodeEnum.CAPTCHA_VERIFY_ERROR);

        // 校验密码
        validatePassword(ucUser.getId(), login.getPassword(), chCooperativeHospital.getPwd());
        return login(ucUser, login);
    }

    private void validateExists(ChCooperativeHospital chCooperativeHospital, UcUser ucUser) {
        // 账号是否存在
        Ensure.that(chCooperativeHospital.getUcUserId()).isNotNull().orThrowBusinessException(ServerErrorCodeEnum.ACCOUNT_NOT_EXISTS);
        Ensure.that(ucUser).isNotNull().orThrowBusinessException(ServerErrorCodeEnum.ACCOUNT_NOT_EXISTS);
    }

    private void validatePassword(Long ucUserId, String originalPassword, String password) {
        // 密码是否正确
        if (Boolean.FALSE.equals(originalPassword.equals(password))) {
            Long failCount = loginFailCacheManager.incr(ucUserId);
            if (failCount > uaaProperties.getLoginFailCount()) {
                throw new BusinessException(ServerErrorCodeEnum.OVER_LOGIN_FAIL_COUNT);
            }
            throw new BusinessException(ServerErrorCodeEnum.INVALID_PASSWORD);
        }
    }


    private Result<LoginResult> login(UcUser ucUser, Login login) {
        if (Boolean.TRUE.equals(isAdministrator(ucUser))) {
            // admin 多点登陆
            StpCooperativeHospitalUtil.login(ucUser.getId(), login.getCaptchaUuId());
        } else {
            StpCooperativeHospitalUtil.login(ucUser.getId());
        }

        // 异步保存登录信息
        ucLoginInfoService.asyncSave(ucUser.getId(), login);
        LoginResult result = new LoginResult(StpCooperativeHospitalUtil.getTokenValue(), false, false, ucUser.getId());
        loginFailCacheManager.del(ucUser.getId());
        return Result.success(result);
    }

    @Override
    public Result<Void> logout() {
        StpCooperativeHospitalUtil.logout();
        return Result.success();
    }

    @Override
    public Result<Void> logoutByLoginId(Long ucUserId) {
        StpCooperativeHospitalUtil.logoutByLoginId(ucUserId);
        return Result.success();
    }

    private boolean isAdministrator(UcUser ucUser) {
        return CollUtil.isNotEmpty(ucUser.getUcRoleList()) && ucUser.getUcRoleList().stream()
                .filter(x -> AccountTypeEnum.isCooperativeHospital(x.getParentId().intValue()))
                .anyMatch(y -> GlobalConstant.ADMIN_STR.equalsIgnoreCase(y.getRoleName()));
    }
}
