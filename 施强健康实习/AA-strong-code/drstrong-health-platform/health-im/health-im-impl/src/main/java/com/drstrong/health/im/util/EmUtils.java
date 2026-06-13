package com.drstrong.health.im.util;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.config.EmProperties;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.domain.vo.EmTokenVo;
import com.easemob.im.server.EMService;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 不要手动new 该文件！！ 使用的时候直接注入就好
 */
@Component
@Slf4j
public class EmUtils {

    public static final String TOKEN_PREFIX = "Bearer %s";

    @Autowired
    EmProperties emProperties;

    @Autowired
    EMService emService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 防止重复远程获取token的redisKey
     */
    private static final String REMOTE_REPEAT_GET_TOKEN_KEY = "IM:REMOTE:REPEAT:GET:TOKEN";

    /**
     * token存储的redisKey
     */
    private static final String ADMIN_TOKEN_REDIS_KEY = "IM:EM:ADMIN:TOKEN";

    /**
     * token 生产环境多台服务器，不能存在内存，需要存在redis中，还需要做超时设置，
     * 因为有效期为2个月，这里只是临时用，就不做过期重新获取操作了  需要用的时候再优化
     */
    // private static String token = "";
    //private static String token = "Bearer YWMtS0mYdiE0Eeywqbe82v1yHgAAAAAAAAAAAAAAAAAAAAFnUXdKKqJH2ap7OwwMiAzcAgMAAAF8MgcplQBPGgDeKRRupgQCstGkZI9kdgm8LR6aUmehstuKvzmQlhv72w";
    // 测试环境账号
    //private static String token = "Bearer YWMtmYazNC4OEeydZV1IDnAuEQAAAAAAAAAAAAAAAAAAAAFXJk5Fo0BOrowvuZFjBdf_AgMAAAF8hkKCZABPGgC1nDZyQaXV4IDPnPKYxBf0tOlTLeiCCcAY0fmwQOLjoQ";

    /*public void initToken() {
        remoteGetToken();
    }*/

    public static UserTypeEnum getUserTypeByAccountType(AccountTypeEnum type) {
        return type == AccountTypeEnum.DOCTOR ? UserTypeEnum.DOCTOR
                : (type == AccountTypeEnum.PATIENT ? UserTypeEnum.PATIENT
                : (type == AccountTypeEnum.ASSISTANT ? UserTypeEnum.ASSISTANT
                : (type == AccountTypeEnum.DOCTOR_HELPER ? UserTypeEnum.DOCTOR_HELPER
                : UserTypeEnum.DOCTOR_ASSISTANT)));
    }

    public static UserTypeEnum getUserTypeByRoleType(Integer type) {
        return type == 2 ? UserTypeEnum.DOCTOR
                : (type == 1 ? UserTypeEnum.PATIENT
                : (type == 3 ? UserTypeEnum.ASSISTANT
                : (type == 7 ? UserTypeEnum.DOCTOR_HELPER : UserTypeEnum.DOCTOR_ASSISTANT)));
    }

    public static Long getUcUserIdByEmUserId(String emUserId) {
        return !emUserId.startsWith(CommonConstant.ASSISTANT) && !emUserId.startsWith(CommonConstant.PATIENT)
                && !emUserId.startsWith(CommonConstant.DOCTOR_ASSISTANT)
                && !emUserId.startsWith(CommonConstant.DOCTOR_HELPER)
                ? Long.valueOf(emUserId) : Long.valueOf(emUserId.substring(1));
    }

    public CommonResponse<String> synSendPost(String postfixUrl, String requestBodyParam) {

        String url = getEmUrl(postfixUrl);
        String token = getAdminToken();
        MediaType jsonMediaType = MediaType.parse("application/json; charset=utf-8");
        okhttp3.RequestBody requestBody = RequestBody.create(jsonMediaType, requestBodyParam);
        Request request = new Request.Builder().url(url).addHeader("Authorization", token).post(requestBody).build();

        return executeCall(url, request);
    }

    public CommonResponse<String> synSendGet(String postfixUrl) {

        String url = getEmUrl(postfixUrl);
        String token = getAdminToken();

        Request request = new Request.Builder().url(url).addHeader("Authorization", token).build();
        return executeCall(url, request);
    }

    public CommonResponse<String> synSendDelete(String postfixUrl) {

        String url = getEmUrl(postfixUrl);
        String token = getAdminToken();
        FormBody body = new FormBody.Builder().build();
        Request request = new Request.Builder().url(url).addHeader("Authorization", token).delete(body).build();

        return executeCall(url, request);
    }

    private CommonResponse<String> executeCall(String url, Request request) {
        OkHttpClient okHttpClient = new OkHttpClient();
        Call call = okHttpClient.newCall(request);
        try (Response response = call.execute()) {
            if (response.isSuccessful()) {
                String successResponse = response.body().string();
                return CommonResponse.success(successResponse);
            } else {
                String failResult = "fail code:" + response.code() + ", msg:" + response.message() ;
                if (!failResult.contains("400")) {
                    log.error(failResult);
                }
                return CommonResponse.fail(failResult);
            }
        } catch (IOException e) {
            log.error("请求异常，url:{}", url, e);
            return CommonResponse.fail();
        }
    }

    /**
     * 获取完整url
     *
     * @param part 前面不需要带 /
     * @return
     */
    public String getEmUrl(String part) {
        String appKey = emProperties.getAppkey();
        if (StringUtils.isEmpty(appKey)) {
            throw new RuntimeException("appKey不能为空");
        }
        String[] split = appKey.split("#");
        String orgName = split[0];
        String appName = split[1];
        StringBuilder urlSb = new StringBuilder();
        urlSb.append(emProperties.getBaseUri()).append("/").append(orgName).append("/")
                .append(appName).append("/").append(part);

        return urlSb.toString();
    }

    /**
     * 获取管理员权限
     * <p>
     * 重要提醒：获取 token 时服务器会返回 token 有效期，具体值参考接口返回的 expires_in 字段值。由于网络延迟等原因，
     * 系统不保证 token 在此值表示的有效期内绝对有效，如果发现 token 使用异常请重新获取新的 token，
     * 比如“http response code”返回 401。另外，请不要频繁向服务器发送获取 token 的请求，同一账号发送此请求超过一定频率会被服务器封号，切记，切记！！
     *
     * @return
     */
    public String getAdminToken() {
        Object token = redisTemplate.opsForValue().get(ADMIN_TOKEN_REDIS_KEY);
        if (token != null && !token.toString().equals("")) {
            return token.toString();
        }
        return remoteGetToken();
    }

    private String remoteGetToken() {
        // 处理并发获取
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(REMOTE_REPEAT_GET_TOKEN_KEY, "1", 5, TimeUnit.SECONDS);
        // 如果并发了 等待处理完后直接从redis获取  获取失败抛异常
        if (absent == null || !absent) {
            log.warn("EmUtils.remoteGetToken 获取环信token信息并发，等待400ms后重新从redis获取, 失败则抛异常");
            try {
                Thread.sleep(400);
            } catch (InterruptedException ignored) {

            }
            Object token = redisTemplate.opsForValue().get(ADMIN_TOKEN_REDIS_KEY);
            if (token != null && !token.toString().equals("")) {
                return token.toString();
            }
            log.error("EmUtils.remoteGetToken 并发从redis获取环信token信息失败，直接抛异常，redisKey={}", ADMIN_TOKEN_REDIS_KEY);
            throw new BusinessException("并发从redis获取环信token信息失败");
        }
        try {
            // 正式开始远程获取token
            String url = this.getEmUrl("token");

            MediaType jsonMediaType = MediaType.parse("application/json; charset=utf-8");
            JSONObject json = new JSONObject();
            json.put("grant_type", "client_credentials");
            json.put("client_id", emProperties.getClientId());
            json.put("client_secret", emProperties.getClientSecret());
            // json.put("ttl", 3600 * 24 * );

            OkHttpClient okHttpClient = new OkHttpClient();
            RequestBody requestBody = RequestBody.create(jsonMediaType, String.valueOf(json));
            Request request = new Request.Builder().url(url).post(requestBody).build();
            Call call = okHttpClient.newCall(request);
            try {
                Response response = call.execute();
                if (response.isSuccessful()) {
                    String result = response.body().string();
                    EmTokenVo emTokenVo = JacksonUtils.parse(result, EmTokenVo.class);
                    if (StringUtils.isEmpty(emTokenVo.getAccess_token())) {
                        log.error("EmUtils.remoteGetToken 获取环信token信息失败，response.body=[{}]", result);
                        throw new BusinessException("获取环信token信息为空");
                    }
                    log.info("EmUtils.remoteGetToken 获取环信token信息成功，emTokenVo：[{}]", emTokenVo);
                    String token = String.format(EmUtils.TOKEN_PREFIX, emTokenVo.getAccess_token());
                    // 存redis  并设置过期时间
                    redisTemplate.opsForValue().set(ADMIN_TOKEN_REDIS_KEY, token, emTokenVo.getExpires_in() - 10, TimeUnit.SECONDS);
                    return token;
                }
                // response.isFail
                log.error("EmUtils.remoteGetToken 获取token失败，code={}", response.code());
                throw new BusinessException("获取环信token信息失败");
            } catch (IOException e) {
                log.error("EmUtils.remoteGetToken 获取环信token信息失败", e);
                throw new BusinessException("获取环信token信息异常");
            }
        } finally {
            redisTemplate.delete(REMOTE_REPEAT_GET_TOKEN_KEY);
        }
    }
}
