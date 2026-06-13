package com.drstrong.health.uaa.service.verify;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.utils.MobileUtil;
import com.drstrong.health.uaa.enumeration.LoginResultEnum;

public class PhoneVerify implements IVerify {
    private String phone;

    public PhoneVerify(String phone) {
        this.phone = phone;
    }

    @Override
    public IBaseResult exec() {
        if (CharSequenceUtil.isEmpty(phone)) {
            return LoginResultEnum.PHONE_EMPTY_ERROR;
        } else if (Boolean.FALSE.equals(MobileUtil.isMobileNum(phone))) {
            return LoginResultEnum.PHONE_FORMAT_ERROR;
        } else {
            return ResultStatus.SUCCESS;
        }
    }
}
