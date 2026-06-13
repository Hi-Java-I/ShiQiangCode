package com.drstrong.health.third.party.tax.linlong.utils;

import cn.hutool.core.map.BiMap;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.drstrong.health.third.party.tax.linlong.dto.request.LinLongRequest;
import com.drstrong.health.third.party.tax.linlong.dto.response.LinLongResult;
import com.drstrong.health.third.party.tax.linlong.properties.CommonProperties;
import com.drstrong.health.third.party.tax.linlong.properties.LinLongProperties;
import com.drstrong.health.third.party.service.IAuthService;
import com.drstrong.health.user.enums.TemplateCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.TreeMap;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 16:47
 */
@Slf4j
@Component
@EnableRetry
public class LinLongRequestUtils {
    private static final String AUTH_HEADER = "authorization";
    private static final String BEARER_PREFIX = "Bearer";

    @Resource(name = "linLongAuthServiceImpl")
    private IAuthService linLongAuthServiceImpl;

    @Resource
    private LinLongProperties linLongProperties;

    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private CommonProperties commonProperties;

    @Retryable(value = BusinessException.class)
    public <T> LinLongResult<T> execute(LinLongRequest linLongRequest) {
        return execute(linLongRequest, true, null);
    }

    @Retryable(value = BusinessException.class)
    public <T> LinLongResult<T> execute(LinLongRequest linLongRequest, boolean needToken) {
        return execute(linLongRequest, needToken, null);
    }

    @Retryable(value = BusinessException.class)
    public <T> LinLongResult<T> execute(LinLongRequest linLongRequest, Class<T> claszz) {
        return execute(linLongRequest, true, claszz);
    }

    public Integer convertTenantId(Integer strongAgencyId) {
        BiMap<Integer, Integer> tenantIdMap = new BiMap<>(linLongProperties.getTenantIdMap());
        if (MapUtil.isNotEmpty(tenantIdMap)) {
            return tenantIdMap.get(strongAgencyId);
        } else {
            log.error("[霖拢云]转TenantId失败，未配置企业ID转换映射配置！");
            return strongAgencyId;
        }
    }

    public Integer convertAgencyId(Integer tenantId) {
        BiMap<Integer, Integer> tenantIdMap = new BiMap<>(linLongProperties.getTenantIdMap());
        if (MapUtil.isNotEmpty(tenantIdMap)) {
            return tenantIdMap.getKey(tenantId);
        } else {
            log.error("[霖拢云]转AgencyId失败，未配置企业ID转换映射配置！");
            return tenantId;
        }
    }

    public Integer convertAgencyIdByContractType(Integer contractType, Integer tenantId) {
        if (1 == contractType) {
            return 0;
        } else {
            return convertAgencyId(tenantId);
        }
    }

    public Integer convertContractIdByTemplateCode(String templateCode, Integer agencyId) {
        Map<String, Integer> strongContractMap = linLongProperties.getStrongContractMap();

        if (MapUtil.isNotEmpty(strongContractMap)) {
            if (templateCode.equals(TemplateCodeEnum.AUTHORIZED_AGENCY_AGREEMENT.getCode())) {
                return strongContractMap.get(templateCode);
            } else if (templateCode.equals(TemplateCodeEnum.MEDICAL_COOPERATION_AGREEMENT.getCode())) {
                return strongContractMap.get(String.format("%s-%s", templateCode, agencyId));
            } else {
                return null;
            }
        } else {
            log.error("[霖拢云]转TemplateCode失败，未配置合同ID转换映射配置！");
            return null;
        }

    }

    public String convertTemplateCodeByContractType(Integer contractType) {
        if (1 == contractType) {
            return TemplateCodeEnum.AUTHORIZED_AGENCY_AGREEMENT.getCode();
        } else if (2 == contractType) {
            return TemplateCodeEnum.MEDICAL_COOPERATION_AGREEMENT.getCode();
        }else {
            log.error("[霖拢云]转TemplateCode失败，未配置合同ID转换映射配置！");
            return CharSequenceUtil.EMPTY;
        }
    }
    /**
     * 默认1秒重试一次，最大重试3次
     *
     * @param linLongRequest
     * @param needToken
     * @param <T>
     * @return
     */
    @Retryable(value = BusinessException.class)
    public <T> LinLongResult<T> execute(LinLongRequest linLongRequest, Boolean needToken, Class<T> claszz) {
        TreeMap<String, Object> executeParams = new TreeMap<>();
        HttpRequest request = buildHttpRequest(linLongRequest, needToken, executeParams);
        log.info("[远程调用霖珑云]url:{}, param:{}", linLongRequest.getUrl(), CharSequenceUtil.maxLength(JSON.toJSONString(executeParams), 3000));
        String result = request.execute().body();
        log.info("[远程调用霖珑云]url:{}, result:{}", linLongRequest.getUrl(), result);
        LinLongResult<T> linLongResult;
        try {

            linLongResult = JSON.parseObject(result, new TypeReference<LinLongResult<T>>() {
            });

            if (null != claszz) {
                linLongResult.setClaszz(claszz);
            }
        } catch (Exception e) {
            log.error("[远程调用霖珑云失败]未知异常 url:{}, result:{}", linLongRequest.getUrl(), result, e);
            throw new BusinessException(result);
        }

        if (null != linLongResult && linLongResult.isSuccess()) {
            return linLongResult;
        } else {
            log.error("[远程调用霖珑云失败]url:{}, result:{}", linLongRequest.getUrl(), result);
            if (Boolean.TRUE.equals(commonProperties.getAlarmDebug())) {
                recover(new BusinessException(result), linLongRequest);
            }
            return linLongResult;
        }
    }

    /**
     * 远程调用霖珑云，失败之后报错
     *
     * @param businessException
     * @param linLongRequest
     * @param <T>
     * @return
     */
    @Recover
    public <T> LinLongResult<T> recover(BusinessException businessException, LinLongRequest linLongRequest) {
        systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.LIN_LONG_YUN.getValue(), linLongRequest.getUrl(), JSON.toJSONString(linLongRequest.getParams()), businessException.getMessage());
        return null;
    }

    private HttpRequest buildHttpRequest(LinLongRequest linLongRequest, Boolean needToken, TreeMap<String, Object> executeParams) {
        executeParams.put("appId", linLongRequest.getAppId());
        HttpRequest request = HttpRequest.post(linLongRequest.getUrl());
        request.setReadTimeout(linLongProperties.getReadTimeout());
        if (Boolean.TRUE.equals(needToken)) {
            if (MapUtil.isNotEmpty(linLongRequest.getParams())) {
                log.info("[远程调用霖珑云]url:{}, 明文参数:{}", linLongRequest.getUrl(), CharSequenceUtil.maxLength(JSON.toJSONString(linLongRequest.getParams()), 3000));
                executeParams.put("text", EncryptionUtils.encrypt(((JSONObject) JSON.toJSON(linLongRequest.getParams())).toJSONString(), linLongRequest.getAppKey()));
            }
            request = request.header(AUTH_HEADER, BEARER_PREFIX + linLongAuthServiceImpl.getAccessToken()).body(JSON.toJSONString(executeParams));
        } else {
            if (MapUtil.isNotEmpty(linLongRequest.getParams())) {
                executeParams.putAll(linLongRequest.getParams());
            }
            request = request.body(JSON.toJSONString(executeParams));
        }
        return request;
    }
}
