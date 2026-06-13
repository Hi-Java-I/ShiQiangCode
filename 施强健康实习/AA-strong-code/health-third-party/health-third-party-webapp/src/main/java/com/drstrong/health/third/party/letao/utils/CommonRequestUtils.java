package com.drstrong.health.third.party.letao.utils;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.net.url.UrlBuilder;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import cn.hutool.http.Method;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.third.party.letao.properties.LetaoUrlProperties;
import com.drstrong.health.third.party.letao.request.CommonRequest;
import com.drstrong.health.third.party.letao.request.LetaoRquest;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.HeaderUtil;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.TreeMap;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/25 9:07
 */
@Component
@Slf4j
public class CommonRequestUtils {

    @Resource
    private LetaoUrlProperties letaoUrlProperties;

    public String execute(HttpServletRequest httpServletRequest, CommonRequest commonRequest, Method method) {
        TreeMap<String, Object> executeParams = new TreeMap<>();
        HttpRequest request = buildHttpRequest(httpServletRequest, commonRequest, executeParams, method);
        log.info("[远程调用]url:{}, param:{}", commonRequest.getUrl(), CharSequenceUtil.maxLength(JSON.toJSONString(executeParams), 3000));
        String result = request.execute().body();
        log.info("[远程调用]url:{}, result:{}", commonRequest.getUrl(), result);
        return result;
    }

    private HttpRequest buildHttpRequest(HttpServletRequest httpServletRequest, CommonRequest commonRequest, TreeMap<String, Object> executeParams, Method method) {
        HttpRequest request = buildRequest(commonRequest, executeParams, method);

        return buildHeaders(httpServletRequest, request);
    }

    private HttpRequest buildRequest(CommonRequest commonRequest, TreeMap<String, Object> executeParams, Method method) {
        HttpRequest request = HttpRequest.post(commonRequest.getUrl());
        request.setMethod(method);
        request.setReadTimeout(letaoUrlProperties.getReadTimeout());

        if (MapUtil.isNotEmpty(commonRequest.getParams())) {
            executeParams.putAll(commonRequest.getParams());
        }

        if (method.equals(Method.GET)) {
            UrlBuilder urlBuilder = UrlBuilder.of(commonRequest.getUrl());
            executeParams.keySet().forEach(key -> urlBuilder.addQuery(key, String.valueOf(executeParams.get(key))));

            request = request.setUrl(urlBuilder);
        } else {
            request = request.body(JSON.toJSONString(executeParams));
        }
        return request;
    }

    private HttpRequest buildHeaders(HttpServletRequest httpServletRequest, HttpRequest request) {
        Enumeration<String> headerNames = httpServletRequest.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = httpServletRequest.getHeader(headerName);
            request.header(headerName, headerValue);
        }
        return request;
    }
}
