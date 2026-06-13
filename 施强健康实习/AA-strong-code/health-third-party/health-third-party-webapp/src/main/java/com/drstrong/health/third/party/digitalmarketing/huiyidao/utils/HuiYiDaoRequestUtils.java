package com.drstrong.health.third.party.digitalmarketing.huiyidao.utils;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.digitalmarketing.huiyidao.properties.HuiYiDaoProperties;
import com.drstrong.health.third.party.model.digitalmarketing.common.response.DigitalMarketResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2025/3/27 9:34
 * @ClassName: HuiYiDaoRequestUtils
 * @Description : 慧医道请求工具类
 */
@Component
@Slf4j
@EnableRetry
public class HuiYiDaoRequestUtils {

    @Resource
    private HuiYiDaoProperties huiYiDaoProperties;

    /**
     * 执行慧医道API请求
     *
     * @param path       接口路径（如：/v1/register/）
     * @param params     业务参数
     * @param resultType 返回结果类型
     * @return 封装后的结果对象
     */
    @Retryable(value = BusinessException.class)
    public <T> DigitalMarketResult<T> execute(String path, Map<String, Object> params, Class<T> resultType) {
        // 1. 参数排序并添加公共参数
        TreeMap<String, Object> sortedParams = new TreeMap<>(params);

        // 2. 生成签名（参数JSON）
        String sign = generateSign(new TreeMap<>(params));

        // 3. 构建完整URL
        String url = huiYiDaoProperties.getBaseUrl() + path;

        // 4. 发送请求并记录日志
        log.info("[慧医道请求] URL: {}, 参数: {}", url, JSONObject.toJSONString(sortedParams));
        HttpResponse response = HttpRequest.post(url)
                .header("API-SECRET-KEY", huiYiDaoProperties.getAuthKey())
                .header("SIGN", sign)
                .header("Content-Type", "application/json")
                .body(JSONObject.toJSONString(sortedParams))
                .execute();
        String responseBody = response.body();
        log.info("[慧医道响应] URL: {}, 响应: {}", url, response);

        // 5. 处理响应
        if (!response.isOk()) {
            throw new BusinessException("请求失败，状态码：" + response.getStatus());
        }
        return JSON.parseObject(responseBody, new TypeReference<DigitalMarketResult<T>>(resultType) {});
    }

    /**
     * 生成签名（复用方法）
     */
    private String generateSign(TreeMap<String, Object> params) {
        params.put("secret", huiYiDaoProperties.getAuthSecret());
        String paramsJson = JSONObject.toJSONString(params);
        return DigestUtils.md5DigestAsHex(paramsJson.getBytes()).toUpperCase();
    }

    /**
     * 必填字段存在性校验（无论是否有值），判断入参是否正确
     *
     * @param params            入参
     * @param requiredFields    必填字段Set
     */
    public void validateRequiredPresence(Map<String, Object> params, Set<String> requiredFields) {
        Set<String> missingFields = requiredFields.stream()
                .filter(field -> !params.containsKey(field))
                .collect(Collectors.toSet());

        if (!missingFields.isEmpty()) {
            throw new BusinessException("缺少必填字段: " + missingFields);
        }
    }

    /**
     * 过滤非法字段（保留：必填字段+白名单合法字段），也就是入参必填＋非必填参数
     *
     * @param params            入参
     * @param allowedFields     允许的字段
     * @param requiredFields    必填字段
     */
    public void filterIllegalFields(Map<String, Object> params,
                                    Set<String> allowedFields,
                                    Set<String> requiredFields) {
        Set<String> allAllowed = new HashSet<>(allowedFields);
        allAllowed.addAll(requiredFields);

        params.keySet().removeIf(key ->
                !allAllowed.contains(key)
        );
    }

    /**
     * 非空校验（仅校验有值的必填字段）
     *
     * @param params            原始输入参数
     * @param requiredFields    接口必填字段集合（即使没有值也需要校验存在性）
     */
    public void validateNotEmpty(Map<String, Object> params, Set<String> requiredFields) {
        requiredFields.stream()
                .filter(params::containsKey)
                .forEach(field -> {
                    Object value = params.get(field);
                    if (ObjectUtil.isEmpty(value)) {
                        throw new BusinessException("字段[" + field + "]不能为空");
                    }
                });
    }
}
