package com.drstrong.health.third.party.aop;

import cn.hutool.crypto.SecureUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.annotation.ThirdPartyAuth;
import com.drstrong.health.third.party.sign.service.ThirdPartyApiInformationService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import javax.security.auth.message.AuthException;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Parameter;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;


@Aspect
@Component
@RequiredArgsConstructor
public class AuthAspect {

    @Resource
    private ThirdPartyApiInformationService authService;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    private HttpServletRequest request;


    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Around("@annotation(authConfig)")
    public Object validateAuth(ProceedingJoinPoint joinPoint, ThirdPartyAuth authConfig) throws Throwable {

        // 1. 获取请求头
        String apiKey = request.getHeader("X-Api-Key");
        String nonce = request.getHeader("X-Nonce");
        String timestamp = request.getHeader("X-Timestamp");
        String clientSign = request.getHeader("X-Signature");

        // 2. 基础校验
        if (StringUtils.isEmpty(apiKey)) {
            throw new BusinessException("Missing required header: X-Api-Key");
        }

        // 3. 校验时间戳
        if (authConfig.checkTimestamp()) {
            validateTimestamp(timestamp, authConfig.timeTolerance());
        }

        // 4. 校验Nonce
        if (authConfig.checkNonce()) {
            validateNonce(nonce);
        }

        // 5. 获取密钥
        String secret = authService.getSecretByKey(apiKey).getThirdPartyApiSecret();

        // 6. 生成服务端签名
        Map<String, String> params = parseRequestParams(joinPoint, request);
        String serverSign = generateSignature(params, nonce, timestamp, secret, apiKey, authConfig.algorithm());

        // 7. 安全比对签名
        if (!MessageDigest.isEqual(clientSign.getBytes(), serverSign.getBytes())) {
            throw new BusinessException("Invalid X-Signature");
        }

        // 8. 新增权限校验
        checkUriPermission(apiKey, request.getRequestURI());

        // 所有校验通过，执行业务逻辑
        return joinPoint.proceed();
    }

    private void validateTimestamp(String timestampStr, long tolerance){
        long timestamp = Long.parseLong(timestampStr);
        long current = System.currentTimeMillis();

        if (Math.abs(current - timestamp) > tolerance * 1000) {
            throw new BusinessException("X-Timestamp expired");
        }
    }

    private void validateNonce(String nonce){
        String redisKey = "nonce:" + nonce;
        Boolean result = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", 5, TimeUnit.MINUTES);

        if (result == null || !result) {
            throw new BusinessException("Duplicate X-Nonce");
        }
    }

    private Map<String, String> parseRequestParams(ProceedingJoinPoint joinPoint, HttpServletRequest request) throws AuthException {
        Map<String, String> params = new HashMap<>();
        Object[] args = joinPoint.getArgs();
        // 获取GET参数
        request.getParameterMap().forEach((key, values) -> {
            if (values.length > 0) params.put(key, values[0]);
        });

        // 处理POST JSON Body
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            try {
                MethodSignature signature = (MethodSignature) joinPoint.getSignature();
                Parameter[] parameters = signature.getMethod().getParameters();

                for (int i = 0; i < parameters.length; i++) {
                    if (parameters[i].isAnnotationPresent(RequestBody.class) && args[i] != null) {
                        Object arg = args[i];
                        // 处理String类型参数
                        if (arg instanceof String) {
                            String jsonStr = (String) arg;
                            if (jsonStr.startsWith("[")) {
                                JSONArray jsonArray = JSONArray.parseArray(jsonStr);
                                for (int k = 0; k < jsonArray.size(); k++) {
                                    JSONObject obj = jsonArray.getJSONObject(k);
                                    AtomicInteger index = new AtomicInteger(k);
                                    obj.forEach((key, value) -> {
                                        String indexedKey = String.format("item%d_%s", index.get(), key);
                                        params.put(indexedKey, value != null ? value.toString() : "");
                                    });
                                }
                            } else {
                                JSONObject json = JSONObject.parseObject(jsonStr);
                                json.forEach((key, value) -> params.put(key, value.toString()));
                            }
                        }
                        // 处理对象数组或集合
                        else if (arg.getClass().isArray() || arg instanceof Collection) {
                            String arrayJson = JSONArray.toJSONString(arg);
                            if (arrayJson.startsWith("[")) {
                                JSONArray jsonArray = JSONArray.parseArray(arrayJson);
                                for (int k = 0; k < jsonArray.size(); k++) {
                                    JSONObject obj = jsonArray.getJSONObject(k);
                                    AtomicInteger index = new AtomicInteger(k);
                                    obj.forEach((key, value) -> {
                                        String indexedKey = String.format("item%d_%s", index.get(), key);
                                        params.put(indexedKey, value != null ? value.toString() : "");
                                    });
                                }
                            }
                        }
                        // 处理单个对象
                        else {
                            Map<String, Object> bodyMap = JSONObject.parseObject(
                                    JSONObject.toJSONString(arg), Map.class
                            );
                            bodyMap.forEach((k, v) ->
                                    params.put(k, v != null ? v.toString() : "")
                            );
                        }
                        break;
                    }
                }
            } catch (Exception e) {
                throw new BusinessException("Error parsing request body: " + e);
            }
        }

        return params;
    }

    private void checkUriPermission(String apiKey, String requestUri) throws AuthException {
        // 获取该API Key允许访问的URI模式列表
        Set<String> allowedPatterns = authService.getAllowedUriPatterns(apiKey);

        // 如果没有配置任何权限，默认拒绝访问
        if (CollectionUtils.isEmpty(allowedPatterns)) {
            throw new BusinessException("API key has no access permissions");
        }
        // 匹配当前请求URI
        boolean hasPermission = allowedPatterns.stream()
                .anyMatch(pattern -> antPathMatcher.match(pattern, requestUri));
        if (!hasPermission) {
            throw new BusinessException("No permission to access: " + requestUri);
        }
    }

    /**
     * 生成HMAC-SHA256签名
     */
    private String generateSignature(Map<String, String> params, String nonce, String timestamp, String secret, String apiKey, String algorithm) {
        // 1. 按字典序排序参数
        Map<String, Object> sortedParams = new TreeMap<>(params);
        sortedParams.put("apiKey", apiKey); // 添加认证参数
        sortedParams.put("nonce", nonce);
        sortedParams.put("timestamp", timestamp);

        // 2. 拼接键值对
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : sortedParams.entrySet()) {
            if (entry.getValue() == null) continue; // 跳过空值
            sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
        }
        if (sb.length() > 0) sb.deleteCharAt(sb.length() - 1); // 删除末尾的&

        // 3. 生成签名
        switch (algorithm.toUpperCase()) {
            case "HMAC-SHA256":
                return SecureUtil.hmacSha256(secret).digestHex(sb.toString());
            case "HMAC-SHA1":
                return SecureUtil.hmacSha1(secret).digestHex(sb.toString());
            case "MD5":
                return SecureUtil.md5(sb.toString());
            default:
                throw new BusinessException("Unsupported algorithm: " + algorithm);
        }
    }
}
