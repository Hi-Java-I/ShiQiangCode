package com.drstrong.health.common.exception;

import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import lombok.Getter;

import java.util.Objects;

/**
 * @ClassName BusinessException
 * @Description 业务异常
 * @Author 周楠
 * @Date 2021/8/18 10:21
 * @Version v1.0
 */
public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 7799116654610030850L;

    @Getter
    private String code;

    public BusinessException(String message) {
        super(message);
        this.code = ResultStatus.FAIL.getCode();
    }

    public BusinessException(Exception e) {
        this(e.getMessage());
    }

    public BusinessException(IBaseResult baseResult) {
        this(baseResult.getCode(), baseResult.getMessage());
    }

    public BusinessException(String code, String message) {
        super(message);
        if (Objects.isNull(code)) {
            code = ResultStatus.ERROR.getCode();
        }
        this.code = code;
    }
}
