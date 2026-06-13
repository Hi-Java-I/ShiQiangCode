package com.drstrong.health.uaa.service.login.impl;

import cn.dev33.satoken.stp.SaLoginModel;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.NetUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.PlatformTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.satoken.at.StpAssistantUtil;
import com.drstrong.health.satoken.at.StpCmsUtil;
import com.drstrong.health.satoken.at.StpDoctorUtil;
import com.drstrong.health.satoken.at.StpPatientUtil;
import com.drstrong.health.third.party.model.letao.response.LetaoUserInfoResponse;
import com.drstrong.health.uaa.domain.BsUserInfo;
import com.drstrong.health.uaa.domain.UcLoginInfo;
import com.drstrong.health.uaa.dto.response.login.LoginResultResponse;
import com.drstrong.health.uaa.enumeration.LoginTypeEnum;
import com.drstrong.health.uaa.feign.LetaoUserCenterRemoteApiPlus;
import com.drstrong.health.uaa.mapper.BsUserInfoMapper;
import com.drstrong.health.uaa.service.IBsUserInfoService;
import com.drstrong.health.uaa.service.IUcLoginInfoService;
import com.drstrong.health.uaa.service.login.IInternalLoginService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class InternalLoginServiceImpl implements IInternalLoginService {
    private static final String LOCAL_IP = "0:0:0:0:0:0:0:1";

    @Resource
    private IUcLoginInfoService ucLoginInfoService;

    @Resource
    private LetaoUserCenterRemoteApiPlus letaoUserCenterRemoteApiPlus;

    @Value("${assistant.custom.login.timeout:604800}")
    private Long assistantCustomLoginTimeout;

    @Value("${doctor.custom.login.id:7967850}")
    private String doctorCustomLoginId;

    @Value("${doctor.custom.login.timeout:3153600}")
    private long doctorCustomLoginTime;


    @Resource
    private BsUserInfoMapper bsUserInfoMapper;

    private List<Long> getDoctorCustomLoginId() {
        if (CharSequenceUtil.isNotEmpty(doctorCustomLoginId)) {
            return CharSequenceUtil.split(doctorCustomLoginId, StrPool.COMMA).stream().map(Long::parseLong).collect(Collectors.toList());
        }

        return Lists.newArrayList();
    }

    @Override
    public String login(String clientIp, Integer accountType, Long ucUserId) {
        Ensure.that(accountType).isNotNull().orThrowParameterException("账户类型accountType参数不能为空！");
        Ensure.that(ucUserId).isNotNull().orThrowParameterException("用户中心ID参数不能为空！");
        String token;
        String gateway = RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.GATEWAY_HEADER);
        if (LOCAL_IP.equalsIgnoreCase(clientIp) || NetUtil.isInnerIP(clientIp) || GlobalConstant.GATEWAY_VALUE.equalsIgnoreCase(gateway)) {
            if (AccountTypeEnum.isDoctor(accountType)) {
                List<Long> doctorCustomLoginId = getDoctorCustomLoginId();
                if (CollUtil.isNotEmpty(doctorCustomLoginId) && doctorCustomLoginId.contains(ucUserId)) {
                    SaLoginModel saLoginModel = new SaLoginModel();
                    saLoginModel.setTimeout(doctorCustomLoginTime);
                    StpDoctorUtil.login(ucUserId, saLoginModel);
                } else {
                    StpDoctorUtil.login(ucUserId);
                }
                // 医生还是走的内部登录需要保存登录信息
                token = StpDoctorUtil.getTokenValue();
            } else if (AccountTypeEnum.isAssistant(accountType)) {
                StpAssistantUtil.login(ucUserId);
                token = StpAssistantUtil.getTokenValue();
            } else if (AccountTypeEnum.isPatient(accountType)) {
                StpPatientUtil.login(ucUserId);
                token = StpPatientUtil.getTokenValue();
            } else if (AccountTypeEnum.isCms(accountType)) {
                // cms多点登录
                StpCmsUtil.login(ucUserId, UUID.fastUUID().toString());
                token = StpCmsUtil.getTokenValue();
            } else {
                throw new UnsupportedOperationException("不支持账户类型走内部登录方式");
            }
            ucLoginInfoService.asyncSave(buildLoginInfo(clientIp, accountType, ucUserId));
            return token;
        } else {
            log.error("非法IP：{}，无法走内部登录逻辑", clientIp);
            throw new UnsupportedOperationException("非法IP");
        }
    }

    @Override
    public void internalLogout(String remoteAddr, Integer accountType, String tokenValue) {
        if (AccountTypeEnum.isCms(accountType)) {
            // cms 退出登录
            StpCmsUtil.logoutByTokenValue(tokenValue);
        } else {
            throw new UnsupportedOperationException("不支持非CMS类型走内部登出方式");
        }
    }

    @Override
    public void internalLogoutById(String remoteAddr, Integer accountType, Long cmsId) {
        if (AccountTypeEnum.isCms(accountType)) {
            // cms 退出登录
            StpCmsUtil.logoutByLoginId(cmsId);
        } else {
            throw new UnsupportedOperationException("不支持非CMS类型走内部登出方式");
        }
    }

    @Override
    public LoginResultResponse mutualRecognition(String token, Integer platformType) {
        Ensure.that(token).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        if (1 == platformType) {
            LetaoUserInfoResponse userIdByToken = letaoUserCenterRemoteApiPlus.getUserIdByToken(token);

            Long userId = userIdByToken.getHuihuiUserId();
            String ucToken = StpAssistantUtil.getTokenValueByLoginId(userId);
            if (CharSequenceUtil.isEmpty(ucToken)) {
                SaLoginModel saLoginModel = new SaLoginModel();
                saLoginModel.setDevice(UUID.fastUUID().toString());
                saLoginModel.setTimeout(assistantCustomLoginTimeout);
                StpAssistantUtil.login(userId, saLoginModel);
                ucToken = StpAssistantUtil.getTokenValue();
            }

            BsUserInfo bsUserInfo = bsUserInfoMapper.selectUcUserByUcUserId(userId);
            LoginResultResponse loginResultResponse = new LoginResultResponse();
            loginResultResponse.setToken(ucToken);
            loginResultResponse.setUserId(String.valueOf(userId));
            loginResultResponse.setUcUserId(userId);
            loginResultResponse.setLetaoUserId(userIdByToken.getUserId());
            loginResultResponse.setErpId(Optional.ofNullable(bsUserInfo).map(BsUserInfo::getErpId).orElse(CharSequenceUtil.EMPTY));
            loginResultResponse.setUserName(Optional.ofNullable(bsUserInfo).map(BsUserInfo::getUserName).orElse(CharSequenceUtil.EMPTY));
            return loginResultResponse;
        }
        return null;
    }


    public UcLoginInfo buildLoginInfo(String clientIp, Integer accountType, Long ucUserId) {
        UcLoginInfo ucLoginInfo = new UcLoginInfo();
        ucLoginInfo.setUserId(ucUserId);
        ucLoginInfo.setIp(clientIp);
        ucLoginInfo.setLoginType(LoginTypeEnum.INTERNAL.getValue());
        ucLoginInfo.setAccountType(accountType);
        // 后续修改，默认走app
        ucLoginInfo.setPlatformType(PlatformTypeEnum.APP.getValue());
        return ucLoginInfo;
    }
}
