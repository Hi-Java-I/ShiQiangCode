package com.drstrong.health.assistant.config;

import com.drstrong.health.common.exception.BusinessException;
import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Collection;
import java.util.HashMap;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/27 14:55.
 */
@Slf4j
public class FeignNotBreakerErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        String body;
        try {
            body = Util.toString(response.body().asReader(Charset.defaultCharset()));
        } catch (IOException e) {
            throw new BusinessException("没有返回消息");
        }
        if (response.status() >= 500) {
            log.error(response.reason());
            throw new BusinessException("错误码异常");
        }
        return new BusinessException("feign 调用失败");
    }
}