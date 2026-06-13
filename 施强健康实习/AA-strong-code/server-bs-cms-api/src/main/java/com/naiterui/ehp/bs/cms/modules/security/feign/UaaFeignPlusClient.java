package com.naiterui.ehp.bs.cms.modules.security.feign;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.api.LoginFacade;
import com.drstrong.health.uaa.dto.response.login.InternalLoginResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/3/28 15:42
 */
@Component
@Slf4j
public class UaaFeignPlusClient {
    @Autowired
    private LoginFacade loginFacade;

    // 后续需要改成用户中心id
    public InternalLoginResponse internal(Long cmsId) {
        Result<InternalLoginResponse> internal = loginFacade.internal(AccountTypeEnum.CMS.getValue(), cmsId);
        if (null != internal && internal.isSuccess()) {
            return internal.getData();
        } else {
            log.error("从health-uaa服务获取token请求失败, response：{}", internal);
            throw new BusinessException("当前会话未登录登录失败");
        }

    }

    public void logout(String env, String tokenValue) {
        Result<Void> logout = loginFacade.internalLogout(env, AccountTypeEnum.CMS.getValue(), tokenValue);
        if (!logout.isSuccess()) {
            log.error("从health-uaa服务logout请求失败");
            throw new BusinessException("当前会话退出登录失败");
        }

    }
    // 后续需要改成用户中心id
    public void internalLogoutById(Long cmsId) {
        Result<Void> logout = loginFacade.internalLogoutById(AccountTypeEnum.CMS.getValue(), cmsId);
        if (!logout.isSuccess()) {
            log.error("从health-uaa服务logout请求失败");
            throw new BusinessException("当前会话退出登录失败");
        }

    }

}
