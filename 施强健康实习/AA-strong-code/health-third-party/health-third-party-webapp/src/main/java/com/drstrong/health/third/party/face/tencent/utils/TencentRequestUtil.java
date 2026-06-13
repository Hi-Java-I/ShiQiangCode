package com.drstrong.health.third.party.face.tencent.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.face.tencent.domain.TicketCache;
import com.drstrong.health.third.party.face.tencent.dto.request.TencentRequest;
import com.drstrong.health.third.party.face.tencent.dto.response.AccessTokenResponse;
import com.drstrong.health.third.party.face.tencent.dto.response.TencentResult;
import com.drstrong.health.third.party.face.tencent.dto.response.Ticket;
import com.drstrong.health.third.party.face.tencent.dto.response.TicketResponse;
import com.drstrong.health.third.party.face.tencent.properties.TencentProperties;
import com.drstrong.health.third.party.face.tencent.service.IFaceAuthService;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.google.common.base.Charsets;
import com.google.common.hash.Hashing;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/2 15:13
 */
@Component
@Slf4j
public class TencentRequestUtil {
    @Resource(name = "tencentAuthServiceImpl")
    private IFaceAuthService tencentAuthService;

    @Resource
    private TencentProperties tencentProperties;

    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    @Retryable(value = BusinessException.class)
    public <T> TencentResult<T> execute(TencentRequest tencentRequest, Class<T> claszz) {
        TreeMap<String, Object> executeParams = new TreeMap<>();
        HttpRequest request = buildHttpRequest(tencentRequest, executeParams);
        log.info("[远程调用腾讯云]url:{}, param:{}", tencentRequest.getUrl(), JSON.toJSONString(executeParams));
        String result = request.execute().body();
        log.info("[远程调用腾讯云]url:{}, result:{}", tencentRequest.getUrl(), result);
        TencentResult<T> tencentResult;
        try {

            tencentResult = JSON.parseObject(result, new TypeReference<TencentResult<T>>() {
            });

            if (null != claszz) {
                tencentResult.setClaszz(claszz);
            }
        } catch (Exception e) {
            log.error("[远程调用腾讯云]未知异常 url:{}, result:{}", tencentRequest.getUrl(), result, e);
            throw new BusinessException(result);
        }
        return tencentResult;
    }


    @Recover
    public <T> TencentResult<T> recover(BusinessException businessException, TencentRequest tencentRequest) {
        systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.TENCENT_CLOUD.getValue(), tencentRequest.getUrl(), JSON.toJSONString(tencentRequest.getParams()), businessException.getMessage());
        return null;
    }

    private HttpRequest buildHttpRequest(TencentRequest tencentRequest, TreeMap<String, Object> executeParams) {
        if (Boolean.TRUE.equals(tencentRequest.isAppIdUnderLine())) {
            executeParams.put("app_id", tencentRequest.getAppId());
        } else {
            executeParams.put("appId", tencentRequest.getAppId());
        }
        executeParams.put("version", tencentRequest.getVersion());
        executeParams.put("nonce", tencentRequest.getNonce());
        HttpRequest request = HttpRequest.post(tencentRequest.getUrl());
        request.setReadTimeout(tencentProperties.getReadTimeout());

        if (MapUtil.isNotEmpty(tencentRequest.getParams())) {
            executeParams.putAll(tencentRequest.getParams());
            TreeMap<String, Object> signExecuteParams = BeanUtil.toBean(executeParams, TreeMap.class);
            signExecuteParams.remove("getFile");
            String sign = choiceSign(tencentRequest.getUrl(), signExecuteParams, Optional.ofNullable(tencentAuthService).map(IFaceAuthService::getAccessToken).map(TicketCache::getTicket).orElse(CharSequenceUtil.EMPTY));
            executeParams.put("sign", sign);
        }
        request = request.body(JSON.toJSONString(executeParams));
        return request;
    }

    public String getClientSign(String userId, String nonce) {
        List<String> values = new ArrayList<>(Arrays.asList(tencentProperties.getAppId(), userId, nonce, tencentProperties.getVersion()));
        return sign(values, getNonceTicket(userId, Optional.ofNullable(tencentAuthService).map(IFaceAuthService::getAccessToken).map(TicketCache::getAccessToken).orElse(CharSequenceUtil.EMPTY)));
    }

    public AccessTokenResponse getToken() {
        String result = CharSequenceUtil.EMPTY;
        HashMap<String, Object> accessTokenRequestMap = new HashMap<>();
        try {
            accessTokenRequestMap.put("app_id", tencentProperties.getAppId());
            accessTokenRequestMap.put("secret", tencentProperties.getSecret());
            accessTokenRequestMap.put("grant_type", "client_credential");
            accessTokenRequestMap.put("version", tencentProperties.getVersion());
            log.info("[腾讯云]获取AccessToken, url:{}, param:{}", tencentProperties.getTokenUrl(), accessTokenRequestMap);
            result = HttpUtil.get(tencentProperties.getTokenUrl(), accessTokenRequestMap);
            AccessTokenResponse accessTokenResponse = JSON.parseObject(result, AccessTokenResponse.class);
            log.info("[腾讯云]获取AccessToken, result:{}", accessTokenResponse);
            return accessTokenResponse;
        } catch (Exception e) {
            log.error("[腾讯云]获取AccessToken失败", e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.TENCENT_CLOUD.getValue(), tencentProperties.getTokenUrl(), JSON.toJSONString(accessTokenRequestMap), result);
            throw new BusinessException(ResultStatus.ERROR);
        }
    }

    public TicketResponse getSignTicket(String accessToken) {
        HashMap<String, Object> ticketMap = new HashMap<>();
        String result = CharSequenceUtil.EMPTY;
        try {
            ticketMap.put("app_id", tencentProperties.getAppId());
            ticketMap.put("access_token", accessToken);
            ticketMap.put("type", "SIGN");
            ticketMap.put("version", tencentProperties.getVersion());
            log.info("[腾讯云]获取SignTicket, url:{}, param:{}", tencentProperties.getTicketUrl(), ticketMap);
            result = HttpUtil.get(tencentProperties.getTicketUrl(), ticketMap);
            TicketResponse ticketResponse = JSON.parseObject(result, TicketResponse.class);
            log.info("[腾讯云]获取SignTicket, result:{}", ticketResponse);
            return ticketResponse;
        } catch (Exception e) {
            log.error("[腾讯云]获取SignTicket失败", e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.TENCENT_CLOUD.getValue(), tencentProperties.getTicketUrl(), JSON.toJSONString(ticketMap), result);
            throw new BusinessException(ResultStatus.ERROR);
        }
    }


    public String getNonceTicket(String userId, String accessToken) {
        TicketResponse ticketResponse = null;
        try {
            HashMap<String, Object> ticketMap = new HashMap<>();
            ticketMap.put("app_id", tencentProperties.getAppId());
            ticketMap.put("access_token", accessToken);
            ticketMap.put("type", "NONCE");
            ticketMap.put("version", tencentProperties.getVersion());
            ticketMap.put("user_id", userId);
            log.info("[腾讯云]获取NonceTicket, url:{}, param:{}", tencentProperties.getTicketUrl(), ticketMap);
            ticketResponse = JSON.parseObject(HttpUtil.get(tencentProperties.getTicketUrl(), ticketMap), TicketResponse.class);
            log.info("[腾讯云]获取NonceTicket, result:{}", ticketResponse);
            return Optional.ofNullable(ticketResponse).map(TicketResponse::getTickets).map(x -> x.get(0)).map(Ticket::getValue).orElse(CharSequenceUtil.EMPTY);
        } catch (Exception e) {
            log.error("[腾讯云]获取NonceTicket失败, userId:{}, result:{}", userId, ticketResponse, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public String choiceSign(String url, TreeMap<String, Object> signExecuteParams, String ticket) {
        if (tencentProperties.getFaceUrl().equals(url)) {
            LinkedHashMap<String, Object> executeParams = new LinkedHashMap<String, Object>();
            executeParams.put("appId", signExecuteParams.get("appId"));
            executeParams.put("userId", signExecuteParams.get("userId"));
            executeParams.put("version", signExecuteParams.get("version"));
            executeParams.put("nonce", signExecuteParams.get("nonce"));
            List<String> valueList = executeParams.values().stream().map(String::valueOf).collect(Collectors.toList());
            return sign(valueList, ticket);
        } else {
            List<String> valueList = signExecuteParams.values().stream().map(String::valueOf).collect(Collectors.toList());
            return sign(valueList, ticket);
        }

    }

    public static String sign(List<String> values, String ticket) { //values传ticket外的其他参数
        if (values == null) {
            throw new BusinessException("values is null");
        }
        values.removeAll(Collections.singleton(null));// remove null
        values.add(ticket);
        java.util.Collections.sort(values);

        StringBuilder sb = new StringBuilder();
        for (String s : values) {
            sb.append(s);
        }
        return Hashing.sha1().hashString(sb, Charsets.UTF_8).toString().toUpperCase();
    }
}
