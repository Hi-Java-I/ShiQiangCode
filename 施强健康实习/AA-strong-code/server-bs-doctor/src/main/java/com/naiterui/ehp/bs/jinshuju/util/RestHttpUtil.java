package com.naiterui.ehp.bs.jinshuju.util;

import java.net.SocketTimeoutException;
import java.net.URI;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.Assert;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 远程请求HTTP工具类，此工具类依赖ioc容器，支持LB
 */
@SuppressWarnings({ "unused", "all" })
public class RestHttpUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(RestHttpUtil.class);
    /**
     * 请求地址
     */
    private String url;
    /**
     * 请求方式
     */
    private HttpMethod method;
    /**
     * header
     */
    private Map<String, String> header;
    /**
     * body
     */
    private String body;
    /**
     * GET: 默认fasle, 请求参数是否需要编码(中文需要编码)
     */
    private boolean needEncode = false;
    /**
     * 请求参数
     */
    private Map<String, ?> paramMap;
    /**
     * 链接超时时间
     */
    private Integer connectTimeout;
    /**
     * 读取超时时间
     */
    private Integer readTimeout;

    private RestHttpUtil() {
    }

    public static RestHttpUtil get() {
        return new RestHttpUtil().method(HttpMethod.GET);
    }

    public static RestHttpUtil post() {
        return new RestHttpUtil().method(HttpMethod.POST);
    }

    public static RestHttpUtil put() {
        return new RestHttpUtil().method(HttpMethod.PUT);
    }

    public static RestHttpUtil delete() {
        return new RestHttpUtil().method(HttpMethod.DELETE);
    }

    public RestHttpUtil method(HttpMethod method) {
        this.method = method;
        return this;
    }

    public RestHttpUtil url(String url) {
        this.url = url;
        return this;
    }

    public RestHttpUtil header(Map<String, String> header) {
        this.header = header;
        return this;
    }

    public RestHttpUtil body(String body) {
        this.body = body;
        return this;
    }

    public RestHttpUtil paramMap(Map<String, ?> paramMap) {
        this.paramMap = paramMap;
        return this;
    }

    public RestHttpUtil needEncode(boolean needEncode) {
        this.needEncode = needEncode;
        return this;
    }

    public RestHttpUtil connectTimeout(Integer connectTimeout) {
        this.connectTimeout = connectTimeout;
        return this;
    }

    public RestHttpUtil readTimeout(Integer readTimeout) {
        this.readTimeout = readTimeout;
        return this;
    }

    /**
     * 获取RestTemplate
     *
     * @return
     */
    private RestTemplate getRestTemplate() {
        RestTemplate restTemplate = SpringContextUtil.getBean(RestTemplate.class);
        Integer customConnectTimeout = Optional.ofNullable(connectTimeout).orElse(RestTemplateUtil.DEFAULT_CONNECT_TIMEOUT);
        Integer customReadTimeout = Optional.ofNullable(readTimeout).orElse(RestTemplateUtil.DEFAULT_READ_TIMEOUT);
        if (RestTemplateUtil.DEFAULT_CONNECT_TIMEOUT.equals(customConnectTimeout) && RestTemplateUtil.DEFAULT_READ_TIMEOUT.equals(
                customReadTimeout)) {
            return restTemplate;
        }
        LOGGER.info("自定义请求超时时间 url:{} connectTimeout:{} readTimeout:{}", url, connectTimeout, readTimeout);
        RestTemplate customRestTemplate = RestTemplateUtil.create(connectTimeout, readTimeout);
        customRestTemplate.setInterceptors(restTemplate.getInterceptors());
        return customRestTemplate;
    }

    /**
     * 执行请求
     *
     * @param responseTypeReference 返回类型
     * @param <T>
     *
     * @return
     */
    public <T> ResponseEntity<T> execute(ParameterizedTypeReference<T> responseTypeReference) {
        LOGGER.info("请求远程地址 请求参数：url = {}, method = {}, header = {}, body = {}, paramMap = {}", url, method, header, body, paramMap);
        if (HttpMethod.GET == method && StringUtils.isNotEmpty(body)) {
            throw new IllegalStateException(String.format("HttpMethod is GET,Body should be null !!! url:%s", url));
        }
        RestTemplate restTemplate = this.getRestTemplate();
        Assert.notNull(restTemplate, "restTemplate 还未初始化");
        Assert.notNull(url, String.format("restTemplate should be null,url:%s", url));
        HttpHeaders requestHeaders = new HttpHeaders();
        Optional.ofNullable(header).orElse(Maps.newHashMap()).forEach(requestHeaders::add);
        long startTime = System.currentTimeMillis();
        try {
            if (StringUtils.isNotEmpty(body)) {
                requestHeaders.setContentType(MediaType.APPLICATION_JSON_UTF8);
                HttpEntity<String> requestEntity = new HttpEntity<>(body, requestHeaders);
                return restTemplate.exchange(url, method, requestEntity, responseTypeReference);
            }
            requestHeaders.add("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
            MultiValueMap<String, Object> requestMap = new LinkedMultiValueMap<>();
            Optional.ofNullable(paramMap).orElse(Maps.newHashMap()).forEach((key, value) -> {
                if (value != null) {
                    if (value instanceof Object[]) {
                        Object[] tempValues = (Object[]) value;
                        requestMap.put(key, Arrays.stream(tempValues)
                                                  .filter(Objects::nonNull)
                                                  .map(Object::toString)
                                                  .collect(Collectors.toCollection(Lists::newArrayList)));
                    } else {
                        requestMap.add(key, value);
                    }
                }
            });
            //如果是get 请求,那么拼接URL参数
            if (HttpMethod.GET == method) {
                UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(url);
                requestMap.forEach((key, objects) -> {
                            uriComponentsBuilder.queryParam(key, objects.toArray());
                        }
                );
                URI uri = uriComponentsBuilder.build(!needEncode).toUri();
                HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(requestMap, requestHeaders);
                return restTemplate.exchange(uri, method, requestEntity, responseTypeReference);
            }
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(requestMap, requestHeaders);
            //这里不使用url传递，默认会编码
            URI uri = UriComponentsBuilder.fromHttpUrl(url).build(true).toUri();
            return restTemplate.exchange(uri, method, requestEntity, responseTypeReference);
        } catch (Exception e) {
            if (e.getCause() instanceof SocketTimeoutException) {
                LOGGER.error("{} 请求超时,请求时间:{} ms", url, System.currentTimeMillis() - startTime);
                return new ResponseEntity<>(HttpStatus.REQUEST_TIMEOUT);
            }
            LOGGER.error("{} 请求失败", url, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } finally {
            LOGGER.info("{} 请求时间:{} ms", url, System.currentTimeMillis() - startTime);
        }
    }
}
