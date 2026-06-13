package com.drstrong.health.uaa.service.login.base.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.domain.login.Login;
import com.drstrong.health.uaa.enumeration.ServerErrorCodeEnum;
import com.drstrong.health.uaa.service.login.base.IBaseLoginService;
import org.springframework.stereotype.Service;

@Service
public class PasswordBaseLoginServiceImpl implements IBaseLoginService {

    public Result<Void> process(Login login) {
        if (CharSequenceUtil.isEmpty(login.getUserName())) {
            return Result.failed(ServerErrorCodeEnum.USERNAME_EMPTY_ERROR);
        }

        if (CharSequenceUtil.isEmpty(login.getPassword())) {
            return Result.failed(ServerErrorCodeEnum.PASSWORD_EMPTY_ERROR);
        }
        return Result.success();
    }
}
