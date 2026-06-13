package com.drstrong.health.user.service.verify;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.user.enums.SmsResultEnum;
import com.drstrong.health.user.utils.SignatureVerifyUtil;

import java.util.Map;
import java.util.TreeMap;

public class SignVerify implements IVerify {
    private final String mobile;
    private final Integer actionType;
    private final Long t;
    private final String sign;

    public SignVerify(String mobile, Integer actionType, Long t, String sign) {
        this.mobile = mobile;
        this.actionType = actionType;
        this.t = t;
        this.sign = sign;
    }

    @Override
    public IBaseResult exec() {
        if (null == actionType || null == t || CharSequenceUtil.isEmpty(sign)) {
            return ResultStatus.PARAM_ERROR;
        }

        Map<String, Object> signParams = new TreeMap<>();
        signParams.put("mobile", mobile);
        signParams.put("actionType", actionType);
        signParams.put("t", t);
        return SignatureVerifyUtil.verifySign(signParams, sign) ? ResultStatus.SUCCESS : SmsResultEnum.SIGN_VALID_ERROR;
    }
}
