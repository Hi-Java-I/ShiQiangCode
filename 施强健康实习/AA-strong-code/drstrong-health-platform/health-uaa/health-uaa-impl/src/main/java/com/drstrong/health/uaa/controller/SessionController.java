package com.drstrong.health.uaa.controller;

import cn.dev33.satoken.exception.NotLoginException;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.satoken.at.*;
import com.drstrong.health.satoken.utils.SaAuthUtil;
import com.drstrong.health.uaa.api.SessionFacade;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/uaa/session")
@Api(tags = "会话信息接口")
@Slf4j
public class SessionController implements SessionFacade {
    private static final String ACCOUNT_NOT_EXISTS_MESSAGE = "不存在账号类型";

    @Override
    public Result<String> getSessionValue(Integer accountType, String sessionKey, String token) {
        return getSession(accountType, sessionKey);
    }

    @Override
    public Result<String> getSessionValueById(Integer accountType, String sessionKey, Long ucUserId) {
        return getSessionByUcUserId(accountType, sessionKey, ucUserId);
    }


    @Override
    public Result<String> getSessionValue(Integer accountType, String sessionKey) {
        log.info("[获取用户Session]，accountType:{}, sessionKey:{}, token:{}", accountType, sessionKey, Optional.ofNullable(RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.TOKEN_HEADER)).orElse(CharSequenceUtil.EMPTY));
        return getSession(accountType, sessionKey);
    }

    @Override
    public Result<String> getTokenById(Integer accountType, Long ucUserId) {
        Ensure.that(accountType).isNotNull().orThrowParameterException("accountType参数不能为空");
        Ensure.that(ucUserId).isNotNull().orThrowParameterException("ucUserId参数不能为空");
        try {
            if (AccountTypeEnum.isPatient(accountType)) {
                return convertResult(String.valueOf(StpPatientUtil.getTokenValueByLoginId(ucUserId)));
            } else if (AccountTypeEnum.isDoctor(accountType)) {
                return convertResult(String.valueOf(StpDoctorUtil.getTokenValueByLoginId(ucUserId)));
            } else if (AccountTypeEnum.isAssistant(accountType)) {
                return convertResult(String.valueOf(StpAssistantUtil.getTokenValueByLoginId(ucUserId)));
            } else if (AccountTypeEnum.isDoctorAssistant(accountType)) {
                return convertResult(String.valueOf(StpDoctorAssistantUtil.getTokenValueByLoginId(ucUserId)));
            } else if (AccountTypeEnum.isDoctorHelper(accountType)) {
                return convertResult(String.valueOf(StpDoctorHelperUtil.getTokenValueByLoginId(ucUserId)));
            } else {
                throw new UnsupportedOperationException(ACCOUNT_NOT_EXISTS_MESSAGE);
            }
        } catch (NotLoginException e) {
            log.warn("[根据UcUserId获取token失败], 账号类型：{}， 失败原因：{}", AccountTypeEnum.getByValue(accountType).getDescription(), e.getMessage(), e);
            return Result.failed(e.getMessage());
        }

    }

    @Override
    public Result<Void> checkToken(Integer accountType) {
        Ensure.that(accountType).isNotNull().orThrowParameterException("accountType参数不能为空");
        try {
            if (AccountTypeEnum.isPatient(accountType)) {
                StpPatientUtil.checkLogin();
            } else if (AccountTypeEnum.isDoctor(accountType)) {
                StpDoctorUtil.checkLogin();
            } else if (AccountTypeEnum.isAssistant(accountType)) {
                StpAssistantUtil.checkLogin();
            } else if (AccountTypeEnum.isDoctorAssistant(accountType)) {
                StpDoctorAssistantUtil.checkLogin();
            } else if (AccountTypeEnum.isDoctorHelper(accountType)) {
                StpDoctorHelperUtil.checkLogin();
            } else {
                throw new UnsupportedOperationException(ACCOUNT_NOT_EXISTS_MESSAGE);
            }
        } catch (NotLoginException e) {
            log.warn("[校验token失败], 账号类型：{}， 失败原因：{}", AccountTypeEnum.getByValue(accountType).getDescription(), e.getMessage(), e);
            throw new BusinessException(ResultStatus.SESSION_INVALID);
        }
        return Result.success();
    }

    @Override
    public Result<Void> checkLogin(@RequestHeader(value = "token", required = false) String token) {
        try {
            log.info("接收到token：{}", token);
          SaAuthUtil.checkLogin();
        } catch (NotLoginException e) {
            throw new BusinessException(ResultStatus.SESSION_INVALID);
        }
        return Result.success();
    }

    @Override
    // 根据token获取用户ID
    public Result<Long> getUserId() {
        try {
            Long ucUserId = Long.valueOf(SaAuthUtil.getUcUserId());
            return Result.success(ucUserId);
        } catch (NotLoginException e) {
            log.warn("[根据token获取用户ID失败]", e);
            throw new BusinessException(ResultStatus.SESSION_INVALID);
        }
    }

    private Result<String> convertResult(String value) {
        Result<String> success = Result.success();
        return success.data(value);
    }

    private Result<String> getSession(Integer accountType, String sessionKey) {
        try {
            if (AccountTypeEnum.isPatient(accountType)) {
                return convertResult(String.valueOf(StpPatientUtil.getSession().get(sessionKey)));
            } else if (AccountTypeEnum.isDoctor(accountType)) {
                return convertResult(String.valueOf(StpDoctorUtil.getSession().get(sessionKey)));
            } else if (AccountTypeEnum.isAssistant(accountType)) {
                return convertResult(String.valueOf(StpAssistantUtil.getSession().get(sessionKey)));
            } else if (AccountTypeEnum.isDoctorAssistant(accountType)) {
                return convertResult(String.valueOf(StpDoctorAssistantUtil.getSession().get(sessionKey)));
            } else if (AccountTypeEnum.isDoctorHelper(accountType)) {
                return convertResult(String.valueOf(StpDoctorHelperUtil.getSession().get(sessionKey)));
            } else {
                throw new UnsupportedOperationException(ACCOUNT_NOT_EXISTS_MESSAGE);
            }
        } catch (NotLoginException e) {
            log.warn("[获取用户Session失败], 账号类型：{}，sessionKey:{}, 失败原因：{}", AccountTypeEnum.getByValue(accountType).getDescription(), sessionKey, e.getMessage(), e);
            return Result.failed(e.getMessage());
        }
    }

    private Result<String> getSessionByUcUserId(Integer accountType, String sessionKey, Long ucUserId) {
        try {
            if (AccountTypeEnum.isPatient(accountType)) {
                return convertResult(String.valueOf(StpPatientUtil.getSessionByLoginId(ucUserId).get(sessionKey)));
            } else if (AccountTypeEnum.isDoctor(accountType)) {
                return convertResult(String.valueOf(StpDoctorUtil.getSessionByLoginId(ucUserId).get(sessionKey)));
            } else if (AccountTypeEnum.isAssistant(accountType)) {
                return convertResult(String.valueOf(StpAssistantUtil.getSessionByLoginId(ucUserId).get(sessionKey)));
            } else if (AccountTypeEnum.isDoctorAssistant(accountType)) {
                return convertResult(String.valueOf(StpDoctorAssistantUtil.getSessionByLoginId(ucUserId).get(sessionKey)));
            } else if (AccountTypeEnum.isDoctorHelper(accountType)) {
                return convertResult(String.valueOf(StpDoctorHelperUtil.getSessionByLoginId(ucUserId).get(sessionKey)));
            } else {
                throw new UnsupportedOperationException(ACCOUNT_NOT_EXISTS_MESSAGE);
            }
        } catch (NotLoginException e) {
            log.warn("[获取用户Session失败], 账号类型：{}，sessionKey:{}, 失败原因：{}", AccountTypeEnum.getByValue(accountType).getDescription(), sessionKey, e.getMessage(), e);
            return Result.failed(e.getMessage());
        }
    }
}
