package com.drstrong.health.im.manager.impl;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.config.EmProperties;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.manager.ImUserManager;
import com.drstrong.health.im.util.MD5Utils;
import com.drstrong.health.imapi.domain.dto.EmUserDTO;
import com.easemob.im.server.EMException;
import com.easemob.im.server.EMService;
import com.easemob.im.server.api.token.Token;
import com.easemob.im.server.model.EMUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;
import com.easemob.im.shaded.reactor.core.publisher.Mono;

@Slf4j
@Component
public class ImUserManagerImpl implements ImUserManager {

    @Autowired
    EMService emService;

    @Autowired
    EmProperties emProperties;

    @Override
    public CommonResponse initRegister(EmUserDTO emUser) {
        CommonResponse<Object> responseVO = CommonResponse.success();
        String emUserId = getEmUserId(emUser);
        String pwd = MD5Utils.getMD5String(emUserId);
        emService.user()
                .create(emUserId, pwd)
                .doOnSuccess(v -> {
                })
                .doOnError(e -> {
                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("初始化注册环信用户失败, emUserId={}, errorMsg={}", emUserId, e.getMessage());
                })
                .onErrorResume(Exception.class, ignore -> Mono.empty())
                .block();
        return responseVO;
    }

    private String getEmUserId(EmUserDTO emUser) {
        String emUserId = "" + emUser.getUserId();
        if (emUser.getAccountType() == AccountTypeEnum.PATIENT) {
            return CommonConstant.PATIENT + emUserId;
        }
        if (emUser.getAccountType() == AccountTypeEnum.ASSISTANT) {
            return CommonConstant.ASSISTANT + emUserId;
        }
        if (emUser.getAccountType() == AccountTypeEnum.DOCTOR_ASSISTANT) {
            return CommonConstant.DOCTOR_ASSISTANT + emUserId;
        }
        if (emUser.getAccountType() == AccountTypeEnum.DOCTOR_HELPER) {
            return CommonConstant.DOCTOR_HELPER + emUserId;
        }
        return emUserId;
    }

    @Override
    public CommonResponse register(EmUserDTO emUser) {
        log.info("开始注册环信用户 userId：{}", emUser.getUserId());
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        CommonResponse<Object> responseVO = CommonResponse.success();
        String emUserId = getEmUserId(emUser);
        String pwd = MD5Utils.getMD5String(emUserId);
        emService.user()
                .create(emUserId, pwd)
                .doOnSuccess(v -> {
                    stopWatch.stop();
                    log.info("注册环信用户成功 emUserId：{} takes：{}秒", emUserId, stopWatch.getTotalTimeSeconds());
                })
                .doOnError(e -> {
                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("注册环信用户失败,emUserId {} caused by:", emUserId, e);
                })
                .onErrorResume(Exception.class, ignore -> Mono.empty())
                .block();
        return responseVO;
    }


    @Override
    public CommonResponse<Token> getToken(EmUserDTO emUser) {
        CommonResponse<Token> responseVO = CommonResponse.success();
        String emUserId = getEmUserId(emUser);
        String pwd = MD5Utils.getMD5String(emUserId);
        emService.user()
                .getToken(emUserId, pwd)
                .doOnSuccess(token -> {
                    responseVO.setData(token);
                })
                .doOnError(e -> {
                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("获取环信token失败,userId {} caused by:", emUserId, e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return responseVO;
    }

    @Override
    public CommonResponse<EMUser> getOne(String userId, UserTypeEnum type) {
        CommonResponse<EMUser> responseVO = CommonResponse.success();
        String emUserId = UserUtil.getEmUserId(userId, type);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        emService.user()
                .get(emUserId)
                .doOnSuccess(emUser -> {
                    responseVO.setData(emUser);
                    stopWatch.stop();
                    log.info("获取环信用户成功 emUserId：{} takes：{}秒", emUserId, stopWatch.getTotalTimeSeconds());
                })
                .doOnError(e -> {
                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.warn("查询环信用户失败,emUserId {}, msg:{}", emUserId, e.getMessage());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return responseVO;
    }

    @Override
    public CommonResponse initDelete(String userId, UserTypeEnum type) {
        CommonResponse<EMUser> responseVO = CommonResponse.success();
        // String emUserId = UserUtil.getEmUserId(userId, type);
        String emUserId = userId;
        emService.user()
                .delete(emUserId)
                .doOnSuccess(v -> {
                    log.info("删除用户成功：{}", emUserId);
                })
                .doOnError(e -> {
                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("删除环信用户失败,emUserId {}, errorMsg={}", emUserId, e.getMessage());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return responseVO;
    }

    @Override
    public CommonResponse delete(String userId, UserTypeEnum type) {
        CommonResponse<EMUser> responseVO = CommonResponse.success();
        String emUserId = UserUtil.getEmUserId(userId, type);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        emService.user()
                .delete(emUserId)
                .doOnSuccess(v -> {
                    stopWatch.stop();
                    log.info("删除环信用户成功 emUserId：{} takes：{}秒", emUserId, stopWatch.getTotalTimeSeconds());
                })
                .doOnError(e -> {
                    responseVO.setResponseCode(ResultStatus.FAIL).setMsg(e.getMessage());
                    log.error("删除环信用户失败,emUserId {} caused by:", emUserId, e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return responseVO;
    }

    @Override
    public Boolean getUserOnlineStatus(String userId, UserTypeEnum type) {
        String emUserId = UserUtil.getEmUserId(userId, type);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        Boolean online = emService.user()
                .isUserOnline(emUserId)
                .doOnSuccess(flag -> {
                    stopWatch.stop();
                    log.info("获取环信用户在线状态成功 emUserId：{} takes：{}秒", emUserId, stopWatch.getTotalTimeSeconds());
                })
                .doOnError(e -> {
                    log.error("获取环信用户在线状态失败,emUserId {} caused by:", emUserId, e);
                    throw new RuntimeException(e);
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return online;
    }

}
