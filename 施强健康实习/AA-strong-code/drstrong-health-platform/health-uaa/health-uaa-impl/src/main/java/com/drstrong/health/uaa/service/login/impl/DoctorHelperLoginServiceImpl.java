package com.drstrong.health.uaa.service.login.impl;

import cn.dev33.satoken.session.SaSession;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.constant.SessionConstants;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.satoken.at.StpDoctorHelperUtil;
import com.drstrong.health.uaa.domain.UcUser;
import com.drstrong.health.uaa.domain.login.Login;
import com.drstrong.health.uaa.domain.login.LoginResult;
import com.drstrong.health.uaa.enumeration.LoginResultEnum;
import com.drstrong.health.uaa.enumeration.ServerErrorCodeEnum;
import com.drstrong.health.uaa.mq.LogoutNotificationProducer;
import com.drstrong.health.uaa.service.IUcLoginInfoService;
import com.drstrong.health.uaa.service.IUcUserService;
import com.drstrong.health.uaa.service.login.ILoginService;
import com.drstrong.health.uaa.service.login.base.BaseLoginFactory;
import com.drstrong.health.user.api.BsDataPermissionFacade;
import com.drstrong.health.user.api.DhDoctorHelperFacade;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.drstrong.health.user.vo.BsDataPermissionVO;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Slf4j
public class DoctorHelperLoginServiceImpl implements ILoginService {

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

    @Autowired
    private DhDoctorHelperFacade doctorHelperFacade;

    /**
     * 密码登录
     *
     * @param login
     * @return
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public Result<LoginResult> byPassword(Login login) {
        //登录信息校验
        Result<Void> process = baseLoginFactory.getServiceByLoginType(login.getLoginType()).process(login);
        if (Boolean.FALSE.equals(process.isSuccess())) {
            return Result.failed(process.getMsg());
        }
        log.info("[医生辅助账号]用户登录,userId:{}", login.getUserName());

        //辅助账号登录验证
        CommonResponse<DoctorHelperInfoVO> loginResult = doctorHelperFacade.loginVerify(login.getUserName(), login.getPassword());
        if (Objects.isNull(loginResult) || Objects.isNull(loginResult.getData())) {
            log.info("[医生辅助账号]用户验证失败,userId:{}", login.getUserName());
            return Result.failed(ServerErrorCodeEnum.LOGIN_ERROR);
        }
        //用户中心数据验证
        UcUser ucUser = ucUserService.selectById(loginResult.getData().getUcUserId());
        if (Objects.isNull(ucUser) || DelFlagEnum.isYes(ucUser.getDelFlag())) {
            return Result.failed(LoginResultEnum.ACCOUNT_NOT_EXISTS);
        }
        if (AccountStatusEnum.isDisable(loginResult.getData().getAccountStatus())) {
            return Result.failed(LoginResultEnum.ACCOUNT_DISABLED);
        }

        //异步保存登录信息
        ucLoginInfoService.asyncSave(ucUser.getId(), login);
        String token = tokenGenerator(ucUser.getId());

        SaSession session = StpDoctorHelperUtil.getSession();
        //功能权限
        List<String> permissions = getDoctorHelperPermissions();
        session.set(SessionConstants.PERMISSIONS, permissions);
        BsDataPermissionVO bsDataPermission = bsDataPermissionFacade.selectByErpId(login.getUserName()).getData();
        //数据权限部门
        session.set(SessionConstants.DATA_PERMISSIONS, Optional.ofNullable(bsDataPermission).map(BsDataPermissionVO::getDeptIds).orElse(CollUtil.newLinkedList()));
        session.set(SessionConstants.ROLES, ucUserService.selectRoleById(ucUser.getId()));

        //医助密码存于ERP
        return Result.success(new LoginResult(token, false, CharSequenceUtil.isEmpty(ucUser.getMobile()), ucUser.getId(), ucUser.isNewRoleUser(), permissions));
    }

    /**
     * 辅助账号权限(暂时写死，后期同步到apollo)
     *
     * @return
     */
    private List<String> getDoctorHelperPermissions() {
        ArrayList<String> permissions = Lists.newArrayList(
                "doctorHelper:news",
                "doctorHelper:communication",
                "doctorHelper:index"
        );
        return permissions;
    }

    /**
     * 生成token
     *
     * @param userId
     * @return
     */
    private String tokenGenerator(Long userId) {
        StpDoctorHelperUtil.login(userId);
        return StpDoctorHelperUtil.getTokenValue();
    }

    @Override
    public Result<Void> logout() {
        StpDoctorHelperUtil.logout();
        logoutNotificationProducer.send(UserMessage.builder().ucUserId(UserUtil.getUserId()).roleId(AccountTypeEnum.DOCTOR_HELPER.getValue()).build());
        return Result.success();
    }

    @Override
    public Result<Void> logoutByLoginId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowParameterException("ucUserId不能为空");
        StpDoctorHelperUtil.logoutByLoginId(ucUserId);
        logoutNotificationProducer.send(UserMessage.builder().ucUserId(ucUserId).roleId(AccountTypeEnum.DOCTOR_HELPER.getValue()).build());
        return Result.success();
    }

    @Override
    public Result<Void> batchLogoutByLoginId(List<Long> ucUserIds) {
        if (CollUtil.isNotEmpty(ucUserIds)) {
            ucUserIds.forEach(StpDoctorHelperUtil::logoutByLoginId);
        }
        return Result.success();
    }
}
