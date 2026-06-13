package com.drstrong.health.user.service.verify;

import com.drstrong.health.common.enums.IBaseResult;

public class SmsSendLimitVerify implements IVerify {
    private String phone;

    public SmsSendLimitVerify(String phone) {
        this.phone = phone;
    }

    @Override
    public IBaseResult exec() {
        return null;
    }
}
