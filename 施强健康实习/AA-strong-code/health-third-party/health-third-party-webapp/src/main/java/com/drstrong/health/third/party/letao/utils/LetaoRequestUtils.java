package com.drstrong.health.third.party.letao.utils;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.net.url.UrlBuilder;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.Method;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.letao.properties.LetaoUrlProperties;
import com.drstrong.health.third.party.letao.request.LeTaoResult;
import com.drstrong.health.third.party.letao.request.LetaoRquest;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.drstrong.health.third.party.tax.linlong.dto.response.LinLongResult;
import com.drstrong.health.third.party.tax.linlong.properties.CommonProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;

import javax.annotation.Resource;
import java.util.TreeMap;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/19 17:13
 */
@Component
@Slf4j
public class LetaoRequestUtils {


    @Resource
    private LetaoUrlProperties letaoUrlProperties;

    @Resource
    private CommonProperties commonProperties;

    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    public <T> LeTaoResult<T> execute(LetaoRquest letaoRquest, Class<T> claszz) {
        return execute(letaoRquest, claszz, Method.POST, null);
    }

    public <T> LeTaoResult<T> execute(LetaoRquest letaoRquest, Class<T> claszz, MultiValueMap<String, String> header) {
        return execute(letaoRquest, claszz, Method.POST, header);
    }

    public <T> LeTaoResult<T> execute(LetaoRquest letaoRquest, Class<T> claszz, Method method) {
        return execute(letaoRquest, claszz, method, null);
    }

    public String execute(LetaoRquest letaoRquest, Method method) {
        TreeMap<String, Object> executeParams = new TreeMap<>();
        HttpRequest request = buildHttpRequest(letaoRquest, executeParams, method);
        log.info("[远程调用乐桃]url:{}, param:{}", letaoRquest.getUrl(), CharSequenceUtil.maxLength(JSON.toJSONString(executeParams), 3000));
        String result = request.execute().body();
        log.info("[远程调用乐桃]url:{}, result:{}", letaoRquest.getUrl(), result);
        return result;
    }


    @Retryable(value = BusinessException.class)
    public <T> LeTaoResult<T> execute(LetaoRquest letaoRquest, Class<T> claszz, Method method, MultiValueMap<String, String> header) {
        TreeMap<String, Object> executeParams = new TreeMap<>();
        HttpRequest request = buildHttpRequest(letaoRquest, executeParams, method, header);
        log.info("[远程调用乐桃]url:{}, param:{}", letaoRquest.getUrl(), CharSequenceUtil.maxLength(JSON.toJSONString(executeParams), 3000));
        String result = request.execute().body();
        log.info("[远程调用乐桃]url:{}, result:{}", letaoRquest.getUrl(), result);
        LeTaoResult<T> leTaoResult;
        try {

            leTaoResult = JSON.parseObject(result, new TypeReference<LeTaoResult<T>>() {
            });

            if (null != claszz) {
                leTaoResult.setClaszz(claszz);
            }
        } catch (Exception e) {
            log.error("[远程调用乐桃]未知异常 url:{}, result:{}", letaoRquest.getUrl(), result, e);
            throw new BusinessException(result);
        }

        if (null != leTaoResult && leTaoResult.isSuccess()) {
            return leTaoResult;
        } else {
            log.error("[远程调用乐桃失败]url:{}, result:{}", letaoRquest.getUrl(), result);
            if (Boolean.TRUE.equals(commonProperties.getLetaoDebug())) {
                recover(new BusinessException(result), letaoRquest);
            }
            return leTaoResult;
        }
    }

    @Recover
    public <T> LinLongResult<T> recover(BusinessException businessException, LetaoRquest letaoRquest) {
        systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.LETAO.getValue(), letaoRquest.getUrl(), JSON.toJSONString(letaoRquest.getParams()), businessException.getMessage());
        return null;
    }


    private HttpRequest buildHttpRequest(LetaoRquest letaoRquest, TreeMap<String, Object> executeParams) {
        return buildHttpRequest(letaoRquest, executeParams, Method.POST);
    }

    private HttpRequest buildHttpRequest(LetaoRquest letaoRquest, TreeMap<String, Object> executeParams, Method method) {
        return buildHttpRequest(letaoRquest, executeParams, method, null);
    }

    private HttpRequest buildHttpRequest(LetaoRquest letaoRquest, TreeMap<String, Object> executeParams, Method method, MultiValueMap<String, String> header) {
        HttpRequest request = HttpRequest.post(letaoRquest.getUrl());
        request.setMethod(method);
        request.setReadTimeout(letaoUrlProperties.getReadTimeout());
        if (MapUtil.isNotEmpty(header)) {
            request.header(header);
        }


        if (MapUtil.isNotEmpty(letaoRquest.getParams())) {
            executeParams.putAll(letaoRquest.getParams());
        }

        if (method.equals(Method.GET)) {
            UrlBuilder urlBuilder = UrlBuilder.of(letaoRquest.getUrl());
            executeParams.keySet().forEach(key -> urlBuilder.addQuery(key, String.valueOf(executeParams.get(key))));

            request = request.setUrl(urlBuilder);
        } else {
            request = request.body(JSON.toJSONString(executeParams));
        }

        return request;
    }
}
