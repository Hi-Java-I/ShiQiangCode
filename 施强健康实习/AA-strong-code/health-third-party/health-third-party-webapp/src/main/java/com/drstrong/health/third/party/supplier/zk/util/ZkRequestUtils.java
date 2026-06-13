package com.drstrong.health.third.party.supplier.zk.util;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.drstrong.health.third.party.supplier.zk.constants.ZkConstant;
import com.drstrong.health.third.party.supplier.zk.dto.request.ApiSendOrderInfo;
import com.drstrong.health.third.party.supplier.zk.dto.request.ZkRequest;
import com.drstrong.health.third.party.supplier.zk.feign.WareDepositRemotePlus;
import com.drstrong.health.third.party.tax.linlong.properties.CommonProperties;
import com.drstrong.health.ware.model.dto.supplier.DepositRequestInfoDTO;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 振康的远程调用类
 *
 * @author liuqiuyi
 * @date 2023/7/12 10:44
 */
@Slf4j
@Component
@EnableRetry
public class ZkRequestUtils {
    private static final String CODE = "code";

    private static final Set<String> SUCCESS_CODE_LIST = Sets.newHashSet("0", "2");

    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private CommonProperties commonProperties;

    @Resource
    private WareDepositRemotePlus wareDepositRemotePlus;

    private Map<String, Object> getSign(ZkRequest zkRequest) {
        String companyCode = zkRequest.getCompanyCode();
        String appSecret = zkRequest.getAppSecret();
        String appKey = zkRequest.getAppKey();
        Map<String, Object> executeParams = zkRequest.getParams();
        executeParams.put("companyCode", companyCode);
        executeParams.put("appKey", appKey);
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        executeParams.put("timestamp", timestamp);
        if (ZkConstant.ZK_SEND_ORDER == zkRequest.getBusinessType()) {
            ApiSendOrderInfo info = new ApiSendOrderInfo();
            info.setAppKey(appKey);
            info.setCompanyCode(companyCode);
            info.setOrderId(zkRequest.getParams().get("orderId").toString());
            info.setTimestamp(timestamp);
            info.setTotalAmount(Double.valueOf(zkRequest.getParams().get("totalAmount").toString()));
            String sign = null;
            try {
                sign = getSignBySHA512(info, appSecret);
            } catch (Exception e) {
                log.error("getSign error", e);
            }
            executeParams.put("sign", sign);
        } else {
            // 整合自定义的参数
            StringBuilder str = new StringBuilder(appSecret);
            str.append("appKey").append(appKey).append("companyCode").append(companyCode);
            if (MapUtil.isNotEmpty(zkRequest.getParams())) {
                if (ZkConstant.ZK_INVENTORY_QUERY == zkRequest.getBusinessType() || ZkConstant.ZK_GOODS_QUERY == zkRequest.getBusinessType()) {
                    str.append("goodsIds").append(zkRequest.getParams().get("goodsIds"));
                } else if (ZkConstant.ZK_CANCEL_ORDER == zkRequest.getBusinessType()) {
                    str.append("orderId").append(zkRequest.getParams().get("orderId"));
                } else if (ZkConstant.ZK_SYNC_ORDER == zkRequest.getBusinessType()) {
                    str.append("orderIds").append(zkRequest.getParams().get("orderIds"));
                }
            }
            str.append("timestamp").append(timestamp).append(appSecret);
            log.info("振康查询库存接口签名：{}", str);
            executeParams.put("sign", DigestUtils.sha512Hex(str.toString()).toUpperCase());
        }
        return executeParams;
    }

    /**
     * 调用振康的远程接口
     * <p> 默认1秒重试一次，最大重试3次 </>
     *
     * @author liuqiuyi
     * @date 2023/7/12 16:10
     */
    @Retryable(value = BusinessException.class, maxAttempts = 3, backoff = @Backoff(delay = 2000L, multiplier = 2))
    public <T> T execute(ZkRequest zkRequest, Class<T> clazz) {
        // 请求远程接口
        String url = zkRequest.getUrl();
        HttpResponse response;
        HttpRequest request;
        String requestBody = JSON.toJSONString(getSign(zkRequest), SerializerFeature.DisableCircularReferenceDetect);
        try {
            request = HttpRequest
                    .post(url)
                    .setReadTimeout(zkRequest.getTimeout())
                    .body(requestBody);
            response = request.execute();
        } catch (Exception e) {
            log.error("[远程调用振康失败]未知异常 url:{}，参数为：{}，异常为：", zkRequest.getUrl(), requestBody, e);
            throw new BusinessException(e.toString());
        }
        String result = response.body();
        log.info("[远程调用振康]url:{}, result:{}", url, result);
        // 保存请求结果
        saveDepositReqInfo(zkRequest, requestBody, result, response.getStatus());
        // 判断状态码是否正常
        JSONObject jsonObject = JSONUtil.parseObj(result);
        String code = jsonObject.getStr(CODE);
        if (StrUtil.isBlank(code) || !SUCCESS_CODE_LIST.contains(code)) {
            log.error("[调用振康返回失败]url:{}, result:{}", zkRequest.getUrl(), result);
            if (Boolean.TRUE.equals(commonProperties.getAlarmDebug())) {
                return sendErrorMsg(new BusinessException(result), zkRequest);
            }
        }
        return JSONUtil.toBean(result, clazz);
    }

    /**
     * 保存请求的参数和结果
     *
     * @author liuqiuyi
     * @date 2023/7/12 16:44
     */
    private void saveDepositReqInfo(ZkRequest zkRequest, String requestBody, String result, Integer httpStatus) {
        DepositRequestInfoDTO request = new DepositRequestInfoDTO();
        request.setReqType(zkRequest.getBusinessType());
        request.setRequestBody(requestBody);
        request.setResponseStr(result);
        request.setHttpStatus(httpStatus);
        request.setBusinessSn(zkRequest.getBusinessSn());
        wareDepositRemotePlus.saveDepositReqInfo(request);
    }

    /**
     * getSign 获取SHA512签名
     *
     * @param systemParam 参数对象
     * @param appSecret   应用secret
     * @return </br>
     * String
     */
    public static String getSignBySHA512(Object param, String appSecret) throws Exception {
        String sysStr = concatParams(getProperty(param));
        StringBuilder resultStr = new StringBuilder("");
        resultStr.append(appSecret).append(sysStr).append(appSecret);
        log.info("振康加密前的字符串：" + resultStr.toString());
        log.info("振康加密后的字符串：" + DigestUtils.sha512Hex(resultStr.toString()).toUpperCase());
        return DigestUtils.sha512Hex(resultStr.toString()).toUpperCase();
    }

    /**
     * 拼接对象属性
     * getProperty </br>
     *
     * @param entityName
     * @return
     * @throws Exception </br>
     *                   Map<String,String>
     */
    public static Map<String, String> getProperty(Object entityName) throws Exception {
        Map<String, String> mapResult = new HashMap<String, String>();
        Class<? extends Object> c = entityName.getClass();
        Field field[] = c.getDeclaredFields();
        for (Field f : field) {
            Object v = invokeMethod(entityName, f.getName(), null);
            if (v == null || "serialVersionUID".equals(f.getName()) || "sign".equals(f.getName()) || "updateTime".equals(f.getName())) {
                continue;
            }
            mapResult.put(f.getName(), v.toString());
        }
        return mapResult;
    }

    /**
     * 获取属性值
     * invokeMethod </br>
     *
     * @param owner
     * @param methodName
     * @param args
     * @return
     * @throws Exception </br>
     *                   Object
     */
    private static Object invokeMethod(Object owner, String methodName, Object[] args) throws Exception {
        Class<? extends Object> ownerClass = owner.getClass();
        methodName = methodName.substring(0, 1).toUpperCase() + methodName.substring(1);
        Method method = null;
        try {
            method = ownerClass.getMethod("get" + methodName);
        } catch (Exception e) {
            return " can't find 'get" + methodName + "' method";
        }
        return method.invoke(owner);
    }

    /**
     * 拼接所有业务参数
     * concatParams </br>
     *
     * @param params2
     * @return </br>
     * String
     */
    private static String concatParams(Map<String, String> params2) {
        Object[] key_arr = params2.keySet().toArray();
        Arrays.sort(key_arr);
        StringBuilder sb = new StringBuilder();
        for (Object key : key_arr) {
            String val = params2.get(key);
            sb.append(key).append(val);
        }
        return sb.toString();
    }

    /**
     * 调用三方接口失败后，发送告警信息
     *
     * @author liuqiuyi
     * @date 2023/7/12 15:53
     */
    @Recover
    public <T> T sendErrorMsg(Throwable throwable, ZkRequest zkRequest) {
        systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.ZK.getValue(), zkRequest.getUrl(), JSON.toJSONString(zkRequest.getParams()), throwable.getMessage());
        return null;
    }
}
