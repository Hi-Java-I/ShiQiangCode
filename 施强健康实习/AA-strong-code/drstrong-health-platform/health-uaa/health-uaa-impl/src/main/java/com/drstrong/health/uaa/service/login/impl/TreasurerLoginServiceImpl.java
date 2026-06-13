package com.drstrong.health.uaa.service.login.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.constant.SessionConstants;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.satoken.at.StpTreasurerUtil;
import com.drstrong.health.uaa.domain.Treasurer;
import com.drstrong.health.uaa.domain.UcUser;
import com.drstrong.health.uaa.domain.erp.ErpLoginResult;
import com.drstrong.health.uaa.domain.login.Login;
import com.drstrong.health.uaa.domain.login.LoginResult;
import com.drstrong.health.uaa.enumeration.ServerErrorCodeEnum;
import com.drstrong.health.uaa.mq.LogoutNotificationProducer;
import com.drstrong.health.uaa.properties.UaaProperties;
import com.drstrong.health.uaa.service.ITreasurerService;
import com.drstrong.health.uaa.service.IUcLoginInfoService;
import com.drstrong.health.uaa.service.IUcUserService;
import com.drstrong.health.uaa.service.login.ILoginService;
import com.drstrong.health.uaa.service.login.base.BaseLoginFactory;
import com.drstrong.health.uaa.utils.AccountUtil;
import com.drstrong.health.user.api.BsDataPermissionFacade;
import com.drstrong.health.user.vo.BsDataPermissionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class TreasurerLoginServiceImpl implements ILoginService {
    @Autowired
    private BaseLoginFactory baseLoginFactory;
    @Autowired
    private ITreasurerService treasurerService;
    @Autowired
    private IUcUserService ucUserService;
    @Autowired
    private IUcLoginInfoService ucLoginInfoService;
    @Autowired
    private UaaProperties uaaProperties;
    @Autowired
    private LogoutNotificationProducer logoutNotificationProducer;
    @Autowired
    private BsDataPermissionFacade bsDataPermissionFacade;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<LoginResult> byPassword(Login login) {
        // 基础校验
        Result<Void> process = baseLoginFactory.getServiceByLoginType(login.getLoginType()).process(login);
        if (Boolean.FALSE.equals(process.isSuccess())) {
            return Result.failed(process.getMsg());
        }

        // 登录
        return login(login);
    }

    private UcUser validateAccount(String username, String password) {
        Treasurer Treasurer = treasurerService.selectByErpId(username);

        // 账号未注册
        Ensure.that(Treasurer).isNotNull().orThrowBusinessException(ServerErrorCodeEnum.ERP_ACCOUNT_NOT_REGISTERED);

        // 账号已冻结
        UcUser ucUser = ucUserService.selectById(Treasurer.getUcUserId());
        AccountUtil.validateDisable(ucUser.getAccountStatus());
        AccountUtil.validateDisable(Treasurer.getAccountStatus());

        // 登录ERP
        ErpLoginResult erpLoginResult = AccountUtil.loginErp(username, password);
        Ensure.that(Boolean.TRUE.equals(erpLoginResult.getSuccess())).isTrue().orThrowBusinessException(erpLoginResult.getMessage());

        return ucUser;
    }

    private Result<LoginResult> login(Login login) {
        // 校验
        UcUser ucUser = validateAccount(login.getUserName(), login.getPassword());

        // 异步保存登录信息
        ucLoginInfoService.asyncSave(ucUser.getId(), login);
        LoginResult result = new LoginResult(tokenGenerator(ucUser.getId()), false, CharSequenceUtil.isEmpty(ucUser.getMobile()), ucUser.getId());

        // 新增财务人员数据权限
        SaSession session = StpTreasurerUtil.getSession();
        BsDataPermissionVO bsDataPermission = bsDataPermissionFacade.selectByErpIdAndRoleId(login.getUserName(), AccountTypeEnum.TREASURER.getValue()).getData();
        session.set(SessionConstants.DATA_PERMISSIONS, Optional.ofNullable(bsDataPermission).map(BsDataPermissionVO::getDeptIds).orElse(CollUtil.newLinkedList()));
        session.set(SessionConstants.ROLES, ucUserService.selectRoleById(ucUser.getId()));

        return Result.success(result);
    }

    private String tokenGenerator(Long userId) {
        // 生成token - 自定义token失效时间
        StpTreasurerUtil.login(userId, SaLoginModel.create().setTimeout(uaaProperties.getTreasurerTokenExpired()).build());
        return StpTreasurerUtil.getTokenValue();
    }

    @Override
    public Result<Void> logout() {
        StpTreasurerUtil.logout();
        logoutNotificationProducer.send(UserMessage.builder().ucUserId(UserUtil.getUserId()).roleId(AccountTypeEnum.TREASURER.getValue()).build());
        return Result.success();
    }

    @Override
    public Result<Void> logoutByLoginId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowParameterException("ucUserId不能为空");
        StpTreasurerUtil.logoutByLoginId(ucUserId);
        logoutNotificationProducer.send(UserMessage.builder().ucUserId(ucUserId).roleId(AccountTypeEnum.TREASURER.getValue()).build());
        return Result.success();
    }
}
