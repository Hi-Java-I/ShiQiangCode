package com.drstrong.health.third.party.digitalmarketing.healthway.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.digitalmarketing.healthway.properties.HealthWayProperties;
import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.common.response.DigitalMarketResult;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

@Data
@Component
@Slf4j
@EnableRetry
public class HealthWayRequestUtils {

    @Resource
    private HealthWayProperties healthWayProperties;

    @Retryable(value = BusinessException.class)
    public <T> DigitalMarketResult<T> execute(CommonRegisterRequest commonRegisterRequest, Class<T> claszz) {
        log.info("[远程健康之路]请求参数 commonRegisterRequest:{}", JSON.toJSONString(commonRegisterRequest));
        String apiUrl = healthWayProperties.getRegisterUrl();
        String appId = healthWayProperties.getAppId();
        String secret = healthWayProperties.getSecret();
        commonRegisterRequest.setTimestamp(Long.toString(System.currentTimeMillis()));
        commonRegisterRequest.setClientId(appId);
        String json = JSON.toJSONString(commonRegisterRequest);
        log.info("[远程健康之路]请求参数 url:{}, param:{}", apiUrl, json);
        String result = httpPost(apiUrl, sign(json, appId, secret));
        log.info("[远程健康之路]请求结果 result:{}", result);
        DigitalMarketResult<T> digitalMarketResult;
        try {
            digitalMarketResult = JSON.parseObject(result, new TypeReference<DigitalMarketResult<T>>() {
            });
            if (null != claszz) {
                digitalMarketResult.setClaszz(claszz);
            }
        } catch (Exception e) {
            log.error("[远程健康之路]未知异常 url:{}, result:{}", apiUrl, result, e);
            throw new BusinessException(result);
        }
        return digitalMarketResult;
    }


    public Map<String, Object> sign(String json, String appId, String secret) {
        JSONObject jsonObject = JSON.parseObject(json);
        Map<String, Object> paramMap = new HashMap<>();
        for (Object key : jsonObject.keySet()) {
            paramMap.put(key.toString(), jsonObject.get(key));
        }
        StringBuilder stringBuilder = new StringBuilder();
        String[] keyArray = paramMap.keySet().toArray(new String[0]);
        Arrays.sort(keyArray);
        stringBuilder.append(appId);
        for (String key : keyArray) {
            stringBuilder.append(key).append(paramMap.get(key));
        }
        String codes = stringBuilder.append(secret).toString();
        String sign = org.apache.commons.codec.digest.DigestUtils.shaHex(codes).toUpperCase();
        paramMap.put("appId", appId);
        paramMap.put("sign", sign);
        return paramMap;
    }

    public String httpPost(String url, Map<String, Object> params) {
        try (CloseableHttpClient httpclient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(url);
            if (params != null && params.size() > 0) {
                List<NameValuePair> valuePairs = new ArrayList<>(
                        params.size());
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    NameValuePair nameValuePair = new BasicNameValuePair(
                            entry.getKey(), String.valueOf(entry.getValue()));
                    valuePairs.add(nameValuePair);
                }
                UrlEncodedFormEntity formEntity = new UrlEncodedFormEntity(
                        valuePairs, "UTF-8");
                httpPost.setEntity(formEntity);
                log.info("请求参数：{}", formEntity);
            }
            try (CloseableHttpResponse resp = httpclient.execute(httpPost)) {
                HttpEntity entity = resp.getEntity();
                return EntityUtils.toString(entity, "UTF-8").trim();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }
}
