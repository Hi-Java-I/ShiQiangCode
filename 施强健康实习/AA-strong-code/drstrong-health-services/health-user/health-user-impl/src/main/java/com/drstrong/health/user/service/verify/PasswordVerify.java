package com.drstrong.health.user.service.verify;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ReUtil;
import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.user.enums.ServerErrorCodeEnum;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class PasswordVerify implements IVerify {
    public static final String PASSWORD_PATTERN = "^(?![^a-z]+$)(?![^A-Z]+$)(?!\\D+$)\\w{6,20}";

    private String password;

    @Override
    public IBaseResult exec() {
        if (CharSequenceUtil.isEmpty(password)) {
            return ServerErrorCodeEnum.PASSWORD_EMPTY;
        } else if (Boolean.FALSE.equals(ReUtil.isMatch(PASSWORD_PATTERN, password))) {
            return ServerErrorCodeEnum.PASSWORD_INVALID;
        } else {
            return ResultStatus.SUCCESS;
        }
    }
}
