package com.drstrong.health.third.party.push.getui.utils;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.drstrong.health.third.party.push.getui.dto.GeTuiResult;
import com.drstrong.health.third.party.push.getui.dto.request.GeTuiRequest;
import com.drstrong.health.third.party.push.getui.properties.GeTuiCommonProperties;
import com.drstrong.health.third.party.push.getui.properties.GeTuiProperties;
import com.drstrong.health.third.party.service.IAuthService;
import com.drstrong.health.third.party.tax.linlong.dto.response.LinLongResult;
import com.drstrong.health.third.party.tax.linlong.utils.EncryptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.TreeMap;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 16:47
 */
@Slf4j
@Component
@EnableRetry
public class GeTuiRequestUtils {
    private static final String AUTH_HEADER = "token";
    @Resource(name = "geTuiAuthServiceImpl")
    private IAuthService geTuiAuthServiceImpl;

    @Resource
    private GeTuiProperties geTuiProperties;

    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private GeTuiCommonProperties geTuiCommonProperties;

    @Retryable(value = BusinessException.class)
    public <T> GeTuiResult<T> execute(GeTuiRequest linLongRequest) {
        return execute(linLongRequest, true, null);
    }

    @Retryable(value = BusinessException.class)
    public <T> GeTuiResult<T> execute(GeTuiRequest linLongRequest, boolean needToken) {
        return execute(linLongRequest, needToken, null);
    }

    @Retryable(value = BusinessException.class)
    public <T> GeTuiResult<T> execute(GeTuiRequest linLongRequest, Class<T> claszz) {
        return execute(linLongRequest, true, claszz);
    }


    /**
     * 默认1秒重试一次，最大重试3次
     *
     * @param geTuiRequest
     * @param needToken
     * @param <T>
     * @return
     */
    @Retryable(value = BusinessException.class)
    public <T> GeTuiResult<T> execute(GeTuiRequest geTuiRequest, Boolean needToken, Class<T> claszz) {
        TreeMap<String, Object> executeParams = new TreeMap<>();
        HttpRequest request = buildHttpRequest(geTuiRequest, needToken, executeParams);
        log.info("[远程调用个推]url:{}, param:{}", geTuiRequest.getUrl(), CharSequenceUtil.maxLength(JSON.toJSONString(executeParams), 5000));
        String result = request.execute().body();
        log.info("[远程调用个推]url:{}, result:{}", geTuiRequest.getUrl(), result);
        GeTuiResult<T> geTuiResult;
        try {

            geTuiResult = JSON.parseObject(result, new TypeReference<GeTuiResult<T>>() {
            });

            if (null != claszz) {
                geTuiResult.setClaszz(claszz);
            }
        } catch (Exception e) {
            log.error("[远程调用个推失败]未知异常 url:{}, result:{}", geTuiRequest.getUrl(), result, e);
            throw new BusinessException(result);
        }

        if (null != geTuiResult && geTuiResult.isSuccess()) {
            return geTuiResult;
        } else {
            log.error("[远程调用个推失败]url:{}, result:{}", geTuiRequest.getUrl(), result);
            if (Boolean.TRUE.equals(geTuiCommonProperties.getAlarmDebug())) {
                recover(new BusinessException(result), geTuiRequest);
            }
            return geTuiResult;
        }
    }

    /**
     * 远程调用个推，失败之后报错
     *
     * @param businessException
     * @param geTuiRequest
     * @param <T>
     * @return
     */
    @Recover
    public <T> LinLongResult<T> recover(BusinessException businessException, GeTuiRequest geTuiRequest) {
        systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.GE_TUI.getValue(), geTuiRequest.getUrl(), JSON.toJSONString(geTuiRequest.getParams()), businessException.getMessage());
        return null;
    }

    private HttpRequest buildHttpRequest(GeTuiRequest geTuiRequest, Boolean needToken, TreeMap<String, Object> executeParams) {
        HttpRequest request = HttpRequest.post(geTuiRequest.getUrl());
        request.setReadTimeout(geTuiProperties.getReadTimeout());
        if (Boolean.TRUE.equals(needToken)) {
            request = request.header(AUTH_HEADER, geTuiAuthServiceImpl.getAccessToken()).body(JSON.toJSONString(executeParams));
        }
        if (MapUtil.isNotEmpty(geTuiRequest.getParams())) {
            executeParams.putAll(geTuiRequest.getParams());
        }
        request = request.body(JSON.toJSONString(executeParams));
        return request;
    }


    public TreeMap<String, Object> convertObjectToTreeMap(Object obj) {
        TreeMap<String, Object> treeMap = new TreeMap<>();

        if (obj instanceof Map) {
            // 处理Map类型
            Map<?, ?> map = (Map<?, ?>) obj;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                Object key = entry.getKey();
                if (!(key instanceof String)) {
                    throw new IllegalArgumentException("Map keys must be of type String.");
                }
                treeMap.put((String) key, entry.getValue());
            }
        } else {
            // 处理自定义对象，使用反射获取字段
            Class<?> clazz = obj.getClass();
            while (clazz != null && clazz != Object.class) {
                for (Field field : clazz.getDeclaredFields()) {
                    field.setAccessible(true); // 允许访问私有字段
                    try {
                        Object value = field.get(obj);
                        treeMap.put(field.getName(), value);
                    } catch (IllegalAccessException e) {
                        log.error("Error accessing field: " + field.getName());
                        e.printStackTrace();
                    }
                }
                clazz = clazz.getSuperclass(); // 处理父类字段
            }
        }
        return treeMap;
    }
}
