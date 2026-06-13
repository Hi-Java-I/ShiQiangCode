package com.drstrong.health.assistant.config;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
@Slf4j
public class FeignErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String methodKey, Response response) {
        String message = StrUtil.EMPTY;
        try {
            message = Util.toString(response.body().asReader());
        } catch (IOException e) {
            return handleIOException(response, e);
        }
        try {
            JSONObject jsonObject = JSONObject.parseObject(message);
            return new BusinessException(jsonObject.getString("code"), jsonObject.getString("message"));
        } catch (JSONException e) {
            return handleJSONException(message, e);
        } catch (Exception e) {
            return handleCommonException(response, message, e);
        }
    }

    private Exception handleIOException(Response response, IOException e) {
        log.error("FeignErrorDecoder IOException->读取响应体失败: {}", response, e);
        return new BusinessException(ResultStatus.BUSINESS_ERROR.getCode(), e.getMessage());
    }

    private Exception handleJSONException(String message, JSONException e) {
        log.error("FeignErrorDecoder JSONException->解析响应中的JSON失败: {}", message, e);
        return new BusinessException(ResultStatus.BUSINESS_ERROR.getCode(), e.getMessage());
    }

    private Exception handleCommonException(Response response, String message, Exception e) {
        log.error("FeignErrorDecoder Exception->处理响应时发生未知错误: response: {}, message: {}, e: {}", response, message, e);
        return new BusinessException(ResultStatus.BUSINESS_ERROR.getCode(), e.getMessage());
    }
}
