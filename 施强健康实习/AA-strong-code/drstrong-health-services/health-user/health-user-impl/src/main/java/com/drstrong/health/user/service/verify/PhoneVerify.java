package com.drstrong.health.user.service.verify;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.utils.MobileUtil;
import com.drstrong.health.user.enums.ServerErrorCodeEnum;

public class PhoneVerify implements IVerify {
    private String phone;

    public PhoneVerify(String phone) {
        this.phone = phone;
    }

    @Override
    public IBaseResult exec() {
        if (CharSequenceUtil.isEmpty(phone)) {
            return ServerErrorCodeEnum.PHONE_EMPTY_ERROR;
        } else if (Boolean.FALSE.equals(MobileUtil.isMobileNum(phone))) {
            return ServerErrorCodeEnum.PHONE_FORMAT_ERROR;
        } else {
            return ResultStatus.SUCCESS;
        }
    }
}
