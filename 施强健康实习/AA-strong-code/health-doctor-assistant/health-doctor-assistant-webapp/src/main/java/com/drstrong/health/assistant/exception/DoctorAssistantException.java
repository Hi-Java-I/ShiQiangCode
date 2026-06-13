package com.drstrong.health.assistant.exception;

import com.drstrong.health.assistant.enums.BizCodeEnum;
import com.drstrong.health.common.exception.BusinessException;

public class DoctorAssistantException extends BusinessException {

    public DoctorAssistantException(String code, String msg) {
        super(code, msg);
    }

    public DoctorAssistantException(BizCodeEnum bizCodeEnum) {
        super(bizCodeEnum.getCode(), bizCodeEnum.getMessage());
    }

}
