package com.drstrong.health.third.party.supplier.yt.util;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.model.supplier.zb.enums.AgencyEnum;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.drstrong.health.third.party.supplier.yt.constants.YtConstant;
import com.drstrong.health.third.party.supplier.yt.dto.request.YtRequest;
import com.drstrong.health.third.party.supplier.yt.dto.response.YtTokenResponse;
import com.drstrong.health.third.party.supplier.yt.properties.YtProperties;
import com.drstrong.health.third.party.supplier.zk.feign.WareDepositRemotePlus;
import com.drstrong.health.third.party.tax.linlong.properties.CommonProperties;
import com.drstrong.health.ware.model.dto.supplier.DepositRequestInfoDTO;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Optional;

/**
 * 英特的远程调用类
 *
 * @author liuqiuyi
 * @date 2023/7/12 10:44
 */
@Slf4j
@Component
@EnableRetry
public class YtRequestUtils {

    /**
     * 英特token缓存时间，英特有效期为60分钟，这里设为58分钟
     */
    private static final Integer EXPIRE = 60 * 58;

    private static final Integer SUCCESS_CODE = 200;

    private static final String REPEAT_MSG = "已存在相同处方记录";

    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private CommonProperties commonProperties;

    @Resource
    private WareDepositRemotePlus wareDepositRemotePlus;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    YtProperties ytProperties;

    /**
     * 获取token
     *
     * @author liuqiuyi
     * @date 2023/7/13 10:53
     */
    private String getToken(AgencyEnum agencyEnum) {
        YtRequest ytRequest = YtRequest.builder()
                .agencyEnum(agencyEnum)
                .url(ytProperties.getAuthenticationToken())
                .businessType(YtConstant.YT_GET_TOKEN)
                .build();
        ytRequest.setBusinessSn(ytRequest.getUser());

        String tokenKey = ytProperties.getYtTokenKeyPre() + ytRequest.getAgencyEnum().getAgencyId();
        // 先从缓存中获取
        String token = Optional.ofNullable(redisUtils.get(tokenKey))
                .map(Object::toString).orElse(null);
        if (StringUtils.isNotBlank(token)) {
            log.info("从redis中获取了英特的token,key:{},token值为:{}", tokenKey, token);
            return token;
        }
        Map<String, Object> executeParams = Maps.newHashMap();
        executeParams.put("user", ytRequest.getUser());
        executeParams.put("password", ytRequest.getPassword());
        executeParams.put("organization", ytRequest.getOrganization());
        // 请求远程接口
        YtTokenResponse ytTokenResponse = doExecute(null, executeParams, ytRequest, YtTokenResponse.class);
        token = ytTokenResponse.getToken();
        // 设置缓存
        log.info("将英特的token设置,key:{},token值为:{}", tokenKey, token);
        redisUtils.set(tokenKey, token, EXPIRE);
        return token;
    }

    /**
     * 调用英特的远程接口
     * <p> 默认1秒重试一次，最大重试3次 </>
     *
     * @author liuqiuyi
     * @date 2023/7/12 16:10
     */
    @Retryable(value = BusinessException.class, maxAttempts = 3, backoff = @Backoff(delay = 2000L, multiplier = 2))
    public <T> T execute(YtRequest ytRequest, Class<T> clazz) {
        // 1.先获取token
        String token = getToken(ytRequest.getAgencyEnum());
        // 2.获取公共头
        Map<String, String> headerMap = buildHeader(token);
        // 3.获取公共参数
        Map<String, Object> executeParams = buildCommonParams();
        if (MapUtil.isNotEmpty(ytRequest.getParams())) {
            executeParams.putAll(ytRequest.getParams());
        }
        return doExecute(headerMap, executeParams, ytRequest, clazz);
    }

    private <T> T doExecute(Map<String, String> headerMap, Map<String, Object> executeParams, YtRequest ytRequest, Class<T> clazz) {
        String url = ytRequest.getUrl();
        log.info("[远程调用英特]url:{}, param:{},headerMap:{}", url, CharSequenceUtil.maxLength(JSON.toJSONString(executeParams), 3000), JSONUtil.toJsonStr(headerMap));
        // 请求远程接口
        HttpResponse response;
        HttpRequest request;
        String requestBody = JSON.toJSONString(executeParams, SerializerFeature.DisableCircularReferenceDetect);
        try {
            request = HttpRequest
                    .post(url)
                    .addHeaders(headerMap)
                    .setReadTimeout(ytRequest.getTimeout())
                    .body(requestBody);
            response = request.execute();
        } catch (Exception e) {
            log.error("[远程调用英特失败]未知异常 url:{}，参数为：{}，异常为：", url, requestBody, e);
            throw new BusinessException(e.toString());
        }
        log.info("[远程调用英特]url:{}, response:{}", url, JSONUtil.toJsonStr(response));
        String result = response.body();
        log.info("[远程调用英特]url:{}, result:{},status:{}", url, result, response.getStatus());
        // 保存请求结果
        saveDepositReqInfo(ytRequest, requestBody, result, response.getStatus());
        // 判断是否重复推送,主要针对订单推送的场景
        if ((StrUtil.isNotBlank(result) && REPEAT_MSG.equals(result))) {
            return JSONUtil.toBean(new JSONObject(), clazz);
        }
        // 判断状态码是否正常
        if (response.getStatus() != SUCCESS_CODE) {
            if (Boolean.TRUE.equals(commonProperties.getAlarmDebug())) {
                log.error("[调用英特返回失败]url:{}, result:{}", url, result);
                return sendErrorMsg(new BusinessException(result), ytRequest);
            }
        } else if (ObjectUtil.equal(SUCCESS_CODE, response.getStatus()) && StrUtil.isBlank(result)) {
            // 这种适用于状态码正常,但是response.body()没有值的情况,返回正常
            return JSONUtil.toBean("{success:200}", clazz);
        }
        return JSONUtil.toBean(result, clazz);
    }


    /**
     * 调用三方接口失败后，发送告警信息
     *
     * @author liuqiuyi
     * @date 2023/7/12 15:53
     */
    @Recover
    public <T> T sendErrorMsg(Throwable throwable, YtRequest ytRequest) {
        systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.YT.getValue(), ytRequest.getUrl(), JSON.toJSONString(ytRequest.getParams()), throwable.getMessage());
        return null;
    }

    /**
     * 保存请求的参数和结果
     *
     * @author liuqiuyi
     * @date 2023/7/12 16:44
     */
    private void saveDepositReqInfo(YtRequest ytRequest, String requestBody, String result, Integer httpStatus) {
        DepositRequestInfoDTO request = new DepositRequestInfoDTO();
        request.setReqType(ytRequest.getBusinessType());
        request.setRequestBody(requestBody);
        request.setResponseStr(result);
        request.setHttpStatus(httpStatus);
        request.setBusinessSn(ytRequest.getBusinessSn());
        wareDepositRemotePlus.saveDepositReqInfo(request);
    }


    /**
     * 组装公共请求参数
     *
     * @author liuqiuyi
     * @date 2023/7/13 11:07
     */
    private Map<String, Object> buildCommonParams() {
        Map<String, Object> commonParamMap = Maps.newHashMapWithExpectedSize(4);
        commonParamMap.put("orgCode", "6");
        commonParamMap.put("source", "shiqiang");
        return commonParamMap;
    }

    /**
     * 组装公共请求头
     *
     * @author liuqiuyi
     * @date 2023/7/13 11:08
     */
    private Map<String, String> buildHeader(String token) {
        Map<String, String> headerMap = Maps.newHashMapWithExpectedSize(4);
        headerMap.put("Authorization", token);
        headerMap.put("Content-Type", "application/json");
        return headerMap;
    }
}
