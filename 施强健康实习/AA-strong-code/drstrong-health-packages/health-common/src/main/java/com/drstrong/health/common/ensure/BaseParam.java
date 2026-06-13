package com.drstrong.health.common.ensure;


import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;

public abstract class BaseParam<T> {
    protected T param;
    protected boolean result;

    public BaseParam(T param) {
        this.param = param;
    }

    public void orThrowParameterException(String message, Object... params) {
        if (!result) {
            throw new BusinessException(ResultStatus.PARAM_ERROR.getCode(), translateErrorMsg(message, params));
        }
    }

    public void orThrowCustomerizedException(RuntimeException e) {
        if (!result) {
            throw e;
        }
    }

    public void orThrowBusinessException(String message) {
        if (!result) {
            throw new BusinessException(message);
        }
    }

    public void orThrowBusinessException(IBaseResult baseResult) {
        if (!result) {
            throw new BusinessException(baseResult);
        }
    }

    private String translateErrorMsg(String message, Object... params) {
        return String.format(message, params);
    }
}
