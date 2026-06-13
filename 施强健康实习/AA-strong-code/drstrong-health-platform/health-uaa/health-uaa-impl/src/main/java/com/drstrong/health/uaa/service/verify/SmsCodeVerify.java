package com.drstrong.health.uaa.service.verify;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.SpringContextHolder;
import com.drstrong.health.uaa.enumeration.LoginResultEnum;
import com.drstrong.health.user.api.SmsFacade;
import com.drstrong.health.user.constants.SmsCacheConstants;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SmsCodeVerify implements IVerify {
    private String mobile;

    private String smsCode;

    public SmsCodeVerify(String mobile, String smsCode) {
        this.mobile = mobile;
        this.smsCode = smsCode;
    }

    @Override
    public IBaseResult exec() {
        SmsFacade smsFacade = SpringContextHolder.getBean(SmsFacade.class);
        Result<String> result = smsFacade.getCode(mobile, SmsCacheConstants.PHONE_LOGIN_KEY);
        String verifyCode = CharSequenceUtil.trim(result.getData());

        if (CharSequenceUtil.isEmpty(smsCode)) {
            return LoginResultEnum.SMS_CODE_EMPTY_ERROR;
        } else if (Boolean.FALSE.equals(verifyCode.equalsIgnoreCase(smsCode))) {
            return LoginResultEnum.SMS_PHONE_VALID_ERROR;
        } else {
            return ResultStatus.SUCCESS;
        }
    }
}
