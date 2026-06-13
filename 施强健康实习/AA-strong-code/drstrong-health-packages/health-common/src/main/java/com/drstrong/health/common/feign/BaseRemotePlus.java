package com.drstrong.health.common.feign;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.function.Function;

/**
 * feign 调用的公共类，定义基础方法
 *
 * @author liuqiuyi
 * @date 2023/11/14 16:44
 */
@Slf4j
public class BaseRemotePlus {

    /**
     * 执行远程调用，如有异常会进行捕获，并打印日志
     *
     * @author liuqiuyi
     * @date 2023/11/14 17:11
     */
    public <T, R> R execute(Function<T, Result<R>> function, T executeRequest) {
        Result<R> result;
        try {
            result = function.apply(executeRequest);
        } catch (Throwable e) {
            log.error("调用远程接口失败,请求的参数为:{},异常信息为:{}", JSONUtil.toJsonStr(executeRequest), e);
            throw e;
        }
        if (Objects.isNull(result) || !result.isSuccess()) {
            log.error("远程接口调用成功,但是返回失败,请求的参数为:{},返回值为:{}", JSONUtil.toJsonStr(executeRequest), JSONUtil.toJsonStr(result));
            throw new BusinessException("调用远程接口失败，请检查");
        }
        return result.getData();
    }
}
