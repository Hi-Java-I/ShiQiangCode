package com.drstrong.health.user.service.verify;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.utils.SpringContextHolder;
import com.drstrong.health.user.cache.SmsCodeCacheManager;
import com.drstrong.health.user.enums.SmsResultEnum;

public class SmsCodeVerify implements IVerify {
    private String mobile;

    private String smsCode;

    private String cacheKey;

    public SmsCodeVerify(String mobile, String smsCode, String cacheKey) {
        this.mobile = mobile;
        this.smsCode = smsCode;
        this.cacheKey = cacheKey;
    }

    @Override
    public IBaseResult exec() {
        SmsCodeCacheManager smsCodeCacheManager = SpringContextHolder.getBean("smsCodeCacheManager", SmsCodeCacheManager.class);
        String verifyCode = smsCodeCacheManager.getSmsCode(mobile, cacheKey);

        if (CharSequenceUtil.isEmpty(smsCode)) {
            return SmsResultEnum.SMS_CODE_EMPTY_ERROR;
        } else if (Boolean.FALSE.equals(verifyCode.trim().equalsIgnoreCase(smsCode))) {
            return SmsResultEnum.SMS_PHONE_VALID_ERROR;
        } else {
            return ResultStatus.SUCCESS;
        }
    }
}
