package com.drstrong.health.third.party.invoice.maycur.cache;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.third.party.invoice.maycur.properties.MaycurProperties;
import com.drstrong.health.third.party.model.invoice.maycur.response.TokenCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/09/06 21:48
 */
@Component
@Slf4j
public class MaycurCacheManager {

    @Resource
    private MaycurProperties maycurProperties;

    @Resource
    private RedisUtils redisUtils;

    public static final String MAYCUR_API_TOKEN_KEY = "MAYCUR:TOKEN";

    public static final String MAYCUR_API_CALLBACK_KEY = "MAYCUR:CALLBACK:%s";

    public void setToken(TokenCache tokenCache) {
        if (null != tokenCache && !tokenCache.isIllegal()) {
            redisUtils.set(MAYCUR_API_TOKEN_KEY, JSON.toJSONString(tokenCache), maycurProperties.getExpireTime());
        }
    }

    public TokenCache getToken() {
        return JSON.parseObject((String) redisUtils.get(MAYCUR_API_TOKEN_KEY), TokenCache.class);
    }

    public void setCallbackParam(String orderSn, MaycurInvoiceCallBackRequest request) {
        log.info("pdfUrl为空,缓存订单号和回调参数,orderSn:{},request:{}", orderSn, JSON.toJSONString(request));
        if (null != request && CharSequenceUtil.isNotEmpty(orderSn)) {
            redisUtils.set(String.format(MAYCUR_API_CALLBACK_KEY, orderSn), JSON.toJSONString(request), maycurProperties.getCallbackExpireTime());
        }
    }

    public void delCallbackParam(String orderSn) {
        log.info("定时任务执行回调删除缓存,orderSn:{}", orderSn);
        if (CharSequenceUtil.isNotEmpty(orderSn)) {
            redisUtils.del(String.format(MAYCUR_API_CALLBACK_KEY, orderSn));
        }
    }

    public MaycurInvoiceCallBackRequest getCallbackParam(String orderSn) {
        MaycurInvoiceCallBackRequest request = null;
        if (CharSequenceUtil.isNotEmpty(orderSn)) {
            request = JSONUtil.toBean(String.valueOf(redisUtils.get(String.format(MAYCUR_API_CALLBACK_KEY, orderSn))), MaycurInvoiceCallBackRequest.class);
        }
        return request;
    }

}
