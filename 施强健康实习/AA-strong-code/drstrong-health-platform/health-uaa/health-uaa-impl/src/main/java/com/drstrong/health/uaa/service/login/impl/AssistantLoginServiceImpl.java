package com.drstrong.health.uaa.service.login.impl;

import cn.dev33.satoken.session.SaSession;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.constant.SessionConstants;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.PlatformTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.satoken.at.StpAssistantUtil;
import com.drstrong.health.uaa.domain.BsUserInfo;
import com.drstrong.health.uaa.domain.UcPostInfo;
import com.drstrong.health.uaa.domain.UcUser;
import com.drstrong.health.uaa.domain.erp.ErpLoginResult;
import com.drstrong.health.uaa.domain.erp.SignInfo;
import com.drstrong.health.uaa.domain.login.Login;
import com.drstrong.health.uaa.domain.login.LoginResult;
import com.drstrong.health.uaa.enumeration.LoginResultEnum;
import com.drstrong.health.uaa.enumeration.ServerErrorCodeEnum;
import com.drstrong.health.uaa.mq.LoginNotificationProducer;
import com.drstrong.health.uaa.mq.LogoutNotificationProducer;
import com.drstrong.health.uaa.service.IBsUserInfoService;
import com.drstrong.health.uaa.service.IUcLoginInfoService;
import com.drstrong.health.uaa.service.IUcPostInfoService;
import com.drstrong.health.uaa.service.IUcUserService;
import com.drstrong.health.uaa.service.login.ILoginService;
import com.drstrong.health.uaa.service.login.base.BaseLoginFactory;
import com.drstrong.health.uaa.utils.AccountUtil;
import com.drstrong.health.user.api.BsDataPermissionFacade;
import com.drstrong.health.user.api.RegisterFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BsUserInfoDTO;
import com.drstrong.health.user.dto.request.register.ErpRegisterRequest;
import com.drstrong.health.user.dto.response.UcUserResponse;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.drstrong.health.user.vo.BsDataPermissionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class AssistantLoginServiceImpl implements ILoginService {
    @Autowired
    private IBsUserInfoService bsUserInfoService;

    @Autowired
    private IUcPostInfoService ucPostInfoService;

    @Autowired
    private RegisterFacade registerFacade;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private IUcUserService ucUserService;

    @Autowired
    private IUcLoginInfoService ucLoginInfoService;

    @Autowired
    private BsDataPermissionFacade bsDataPermissionFacade;

    @Autowired
    private BaseLoginFactory baseLoginFactory;

    @Autowired
    private LogoutNotificationProducer logoutNotificationProducer;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public Result<LoginResult> byPassword(Login login) {
        // 基础校验
        Result<Void> process = baseLoginFactory.getServiceByLoginType(login.getLoginType()).process(login);
       if (Boolean.FALSE.equals(process.isSuccess())) {
           return Result.failed(process.getMsg());
       }

        // 旧医助端将用户信息打印出来，不作改动，方便排查问题
        log.info("[医助]用户登录,userId:{},password:{}", login.getUserName(), login.getPassword());
        ErpLoginResult erpLoginResult = AccountUtil.loginErp(login.getUserName(), login.getPassword());
        if (null != erpLoginResult) {
            if (Boolean.TRUE.equals(erpLoginResult.getSuccess())) {
                SignInfo signInfo = erpLoginResult.getSignInfo();
                UcPostInfo ucPostInfo = buildUcPostInfo(signInfo);
                // ERP登录成功，走登录逻辑
                Integer companyId = signInfo.getCompanyId();
                companyId = null == companyId ? 0 : companyId;
                Result<LoginResult> result = registerAndLogin(login, signInfo.getTrueName(), companyId.longValue());
                if (result.isSuccess()) {
                    // 生成岗位的信息
                    ucPostInfoService.generatePostInfoAndBindRole(result.getData().getUcUserId(), ucPostInfo);
                    // 更新用户信息
                    ucUserFacade.updateAssistant(buildBsUserInfoDTO(signInfo));
                } else {
                    log.error("登录异常：erpId:{}, 错误原因：{}", login.getUserName(), result.getMsg());
                    throw new BusinessException(ServerErrorCodeEnum.LOGIN_ERROR);
                }

                return result;
            } else {
                return Result.failed(erpLoginResult.getMessage());
            }
        }
        return Result.failed(ServerErrorCodeEnum.ERP_LOGIN_ERROR);
    }

    public Result<LoginResult> registerAndLogin(Login login, String trueName, Long companyId) {

        BsUserInfo bsUserInfo = bsUserInfoService.selectUcUserByErpId(login.getUserName());
        UcUser ucUser;
        // 注册流程
        if (null == bsUserInfo || null == bsUserInfo.getUcUserId()) {
            // 如果对应的erpId不存在用户中心的ID，走注册流程
            try {
                // 医助注册流程
                Result<UcUserResponse> erp = registerFacade.erp(buildErpRegisterRequest(login.getUserName(), trueName, companyId));
                if (erp.isSuccess()) {
                    ucUser = BeanUtil.toBean(erp.getData(), UcUser.class);
                } else {
                    log.error("[医助]注册用户失败，失败原因：{}", erp.getMsg());
                    throw new BusinessException(ResultStatus.FAIL);
                }
            } catch (Exception e) {
                log.error("注册用户失败", e);
                return Result.failed(ResultStatus.FAIL);
            }
        } else {
            ucUser = ucUserService.selectById(bsUserInfo.getUcUserId());
        }

        // 登录流程
        return login(ucUser, login);
    }

    private ErpRegisterRequest buildErpRegisterRequest(String erpId, String trueName, Long companyId) {
        ErpRegisterRequest request = new ErpRegisterRequest();
        request.setErpId(erpId);
        request.setRealName(trueName);
        request.setCompanyId(companyId);
        request.setAccountType(AccountTypeEnum.ASSISTANT.getValue());
        request.setPlatformType(PlatformTypeEnum.APP.getValue());
        return request;
    }

    private BsUserInfoDTO buildBsUserInfoDTO(SignInfo signInfoDTO) {
        BsUserInfoDTO result = new BsUserInfoDTO();
        result.setErpId(signInfoDTO.getStaffSn());
        result.setCompanyId(null == signInfoDTO.getCompanyId() ? 0L : signInfoDTO.getCompanyId().longValue());
        result.setDepartmentId(null == signInfoDTO.getDeptId() ? 0L : signInfoDTO.getDeptId().longValue());
        result.setTitleId(null == signInfoDTO.getJobId() ? 0L : signInfoDTO.getJobId().longValue());
        return result;
    }

    private Result<LoginResult> login(UcUser ucUser, Login login) {
        if (AccountStatusEnum.isDisable(ucUser.getAccountStatus())) {
            return Result.failed(LoginResultEnum.ACCOUNT_DISABLED);
        }

        if (DelFlagEnum.isYes(ucUser.getDelFlag())) {
            return Result.failed(LoginResultEnum.ACCOUNT_NOT_EXISTS);
        }

        if (Boolean.TRUE.equals(bsUserInfoService.isResignedByErpId(login.getUserName()))) {
            return Result.failed(LoginResultEnum.ACCOUNT_DISABLED);
        }

        // 异步保存登录信息
        ucLoginInfoService.asyncSave(ucUser.getId(), login);

        String token = tokenGenerator(ucUser.getId());

        SaSession session = StpAssistantUtil.getSession();
        List<String> permissions = ucUserService.selectPermsById(ucUser.getId());
        // 功能权限
        session.set(SessionConstants.PERMISSIONS, permissions);
        BsDataPermissionVO bsDataPermission = bsDataPermissionFacade.selectByErpId(login.getUserName()).getData();
        // 数据权限部门
        session.set(SessionConstants.DATA_PERMISSIONS, Optional.ofNullable(bsDataPermission).map(BsDataPermissionVO::getDeptIds).orElse(CollUtil.newLinkedList()));
        session.set(SessionConstants.ROLES, ucUserService.selectRoleById(ucUser.getId()));

        // 医助密码存于ERP
        return Result.success(new LoginResult(token, false, CharSequenceUtil.isEmpty(ucUser.getMobile()), ucUser.getId(), ucUser.isNewRoleUser(), permissions));
    }

    private String tokenGenerator(Long userId) {
        // 生成token
        StpAssistantUtil.login(userId);
        return StpAssistantUtil.getTokenValue();
    }

    private UcPostInfo buildUcPostInfo(SignInfo signInfo) {
        UcPostInfo ucPostInfo = null;
        if (null != signInfo) {
            ucPostInfo = new UcPostInfo();
            ucPostInfo.setPostId(signInfo.getJobId());
            ucPostInfo.setCompanyId(signInfo.getCompanyId());
            ucPostInfo.setPostName(signInfo.getJobName());
            ucPostInfo.setCompanyName(signInfo.getCompanyName());
            ucPostInfo.init();
        }
        return ucPostInfo;
    }

    @Override
    public Result<Void> logout() {
        StpAssistantUtil.logout();
        logoutNotificationProducer.send(UserMessage.builder().ucUserId(UserUtil.getUserId()).roleId(AccountTypeEnum.ASSISTANT.getValue()).build());
        return Result.success();
    }

    @Override
    public Result<Void> logoutByLoginId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowParameterException("ucUserId不能为空");
        StpAssistantUtil.logoutByLoginId(ucUserId);
        logoutNotificationProducer.send(UserMessage.builder().ucUserId(ucUserId).roleId(AccountTypeEnum.ASSISTANT.getValue()).build());
        return Result.success();
    }

    @Override
    public Result<Void> batchLogoutByLoginId(List<Long> ucUserIds) {
        if (CollUtil.isNotEmpty(ucUserIds)) {
            ucUserIds.forEach(StpAssistantUtil::logoutByLoginId);
        }
        return Result.success();
    }
}
