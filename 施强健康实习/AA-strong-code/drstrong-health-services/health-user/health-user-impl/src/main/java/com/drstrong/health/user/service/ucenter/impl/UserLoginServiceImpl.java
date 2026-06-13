package com.drstrong.health.user.service.ucenter.impl;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.uaa.api.LoginFacade;
import com.drstrong.health.uaa.dto.request.login.BatchLogoutRequest;
import com.drstrong.health.user.service.ucenter.IUcUserRoleService;
import com.drstrong.health.user.service.ucenter.IUserLoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserLoginServiceImpl implements IUserLoginService {
    @Autowired
    private IUcUserRoleService ucUserRoleService;

    @Autowired
    private LoginFacade loginFacade;

    @Async("asyncServiceExecutor")
    public void batchLogoutByRoleId(Integer roleId) {
        if (null != roleId && 0 != roleId) {
            List<Long> ucUserIds = ucUserRoleService.selectUcUserIdByRoleId(roleId.longValue());
            BatchLogoutRequest request = new BatchLogoutRequest();
            request.setAccountType(AccountTypeEnum.ASSISTANT.getValue());
            request.setUcUserIds(ucUserIds);
            loginFacade.batchLogoutById(request);
        }
    }
}
