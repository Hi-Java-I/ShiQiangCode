package com.drstrong.health.order.utils;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

/**
 * @author Mars
 * @description 远程工具类
 * @createDate 2021/12/24 17:13
 */
@Slf4j
public class RemoteUtil {

    private RemoteUtil() {}

    public static <T> T getData(Supplier<Result<T>> supplier) {
        try {
            Result<T> result = supplier.get();
            return result.getData();
        } catch (Exception e) {
            log.error("远程调用出现异常", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public static <T> T getResult(Supplier<T> supplier) {
        try {
            return supplier.get();
        } catch (Exception e) {
            log.error("远程调用出现异常", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
