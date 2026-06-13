package com.drstrong.health.order.third.invoice.nuonuo.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.order.third.invoice.nuonuo.service.INuonuoInvoiceService;
import com.drstrong.health.order.third.invoice.nuonuo.utils.Encryption;
import com.drstrong.health.order.third.invoice.properties.NuonuoInvoiceProperties;
import com.drstrong.health.redis.utils.RedissLockUtil;
import lombok.extern.slf4j.Slf4j;
import nuonuo.open.sdk.NNOpenSDK;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @author Mars
 * @description 诺诺发票服务实现类
 * @createDate 2021/12/30 17:43
 */
@Slf4j
@Service
public class NuonuoInvoiceServiceImpl implements INuonuoInvoiceService {

    @Autowired
    private NuonuoInvoiceProperties nuonuoInvoiceProperties;

    private static final String NUONUO_INVOICE_ACCESS_TOKEN = "nuonuo_invoice::access_token";
    private static final String NUONUO_INVOICE_ACCESS_TOKEN_LOCK = "nuonuo_invoice::access_token_lock";

    // 正式环境
    private static final String NUONUO_INVOICE_URL = "https://sdk.nuonuo.com/open/v1/services";

    // 沙箱环境
//    private static final String NUONUO_INVOICE_URL = "https://sandbox.nuonuocs.cn/open/v1/services";

    private static final String SAVE_SCAN_TEMP_METHOD = "nuonuo.ElectronInvoice.saveScanTemp";

    // 开票结果查询接口
    private static final String QUERY_INVOICE_RESULT = "nuonuo.ElectronInvoice.queryInvoiceResult";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * @description: access_token是开发者调用开放平台接口的调用凭据，也叫做令牌(access_token)。
     *  开发者通过应用参数向诺诺开放平台调用令牌接口地址获取access_token。
     *  令牌有效期默认24h（也可在创建应用时设置token永不过期），且令牌30天内的调用上限为50次 ，请开发者做好令牌的管理。
     * @author: Mars
     * @date: 2021/12/30 19:06
     */
    public JSONObject getMerchantToken() {
        // 请求诺诺接口获取token
        NNOpenSDK sdk = NNOpenSDK.getIntance();
        String result = sdk.getMerchantToken(nuonuoInvoiceProperties.getAppKey(), nuonuoInvoiceProperties.getAppSecret());
        log.info("getMerchantToken result={}", result);
        return JSON.parseObject(result);
    }

    @Override
    public String getAccessToken() {
        return getAccessToken(false);
    }

    @Override
    public JSONObject saveScanTemp(String content) {
        log.info("saveScanTemp content={}", content);

        NNOpenSDK sdk = NNOpenSDK.getIntance();

        String token = null;
        if (StringUtils.isNotEmpty(nuonuoInvoiceProperties.getTestToken())) {
            token = nuonuoInvoiceProperties.getTestToken(); // 访问令牌
        } else {
            token = getAccessToken(); // 访问令牌
        }
        String senid = UUID.randomUUID().toString().replace("-", ""); // 唯一标识，32位随机码，无需修改，保持默认即可

        String result = sdk.sendPostSyncRequest(NUONUO_INVOICE_URL, senid,
                nuonuoInvoiceProperties.getAppKey(), nuonuoInvoiceProperties.getAppSecret(), token,
                nuonuoInvoiceProperties.getTaxnum(), SAVE_SCAN_TEMP_METHOD, content);
        log.info("saveScanTemp result={}", result);
        return JSON.parseObject(result);
    }

    @Override
    public String getInvoiceUrlByScan(String orderSn) {
        String h5appSecret = nuonuoInvoiceProperties.getH5appSecret();
        String keystr = h5appSecret.substring(0, 8);
        String iv = h5appSecret.substring(8);

        try {
            String orderAuto = Encryption.encrypt(StringUtils.right(orderSn, 4), keystr, iv);
            String s = nuonuoInvoiceProperties.getSaoMaS() + ":" + orderSn.substring(0, orderSn.length() - 4) + ":" + orderAuto;
            return "https://nnfp.jss.com.cn/invoice/scan/k.action?s=" + s;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public JSONObject queryInvoiceResult(String content) {
        log.info("queryInvoiceResult content={}", content);

        NNOpenSDK sdk = NNOpenSDK.getIntance();

        String token = null;
        if (StringUtils.isNotEmpty(nuonuoInvoiceProperties.getTestToken())) {
            token = nuonuoInvoiceProperties.getTestToken(); // 访问令牌
        } else {
            token = getAccessToken(); // 访问令牌
        }
        String senid = UUID.randomUUID().toString().replace("-", ""); // 唯一标识，32位随机码，无需修改，保持默认即可

        String result = sdk.sendPostSyncRequest(NUONUO_INVOICE_URL, senid,
                nuonuoInvoiceProperties.getAppKey(), nuonuoInvoiceProperties.getAppSecret(), token,
                nuonuoInvoiceProperties.getTaxnum(), QUERY_INVOICE_RESULT, content);
        log.info("saveScanTemp result={}", result);
        return JSON.parseObject(result);
    }

    public String getAccessToken(boolean forceRefresh) {
        if (!forceRefresh) {
            String accessTokenCache = stringRedisTemplate.opsForValue().get(NUONUO_INVOICE_ACCESS_TOKEN);
            if (StringUtils.isNotEmpty(accessTokenCache)) {
                return accessTokenCache;
            }
        }

        String accessToken;

        boolean locked = false;
        try {
            do {
                locked = RedissLockUtil.tryLock(NUONUO_INVOICE_ACCESS_TOKEN_LOCK, TimeUnit.MILLISECONDS, 100, 30000);
                if (!forceRefresh) {
                    String accessTokenCache = stringRedisTemplate.opsForValue().get(NUONUO_INVOICE_ACCESS_TOKEN);
                    if (StringUtils.isNotEmpty(accessTokenCache)) {
                        return accessTokenCache;
                    }
                }
            } while (!locked);

            // 调用获取token接口，同步更新缓存中的token
            JSONObject tokenJ = getMerchantToken();
            accessToken = extractAccessToken(tokenJ);
        } finally {
            if (locked) {
                RedissLockUtil.unlock(NUONUO_INVOICE_ACCESS_TOKEN_LOCK);
            }
        }

        return accessToken;
    }

    private String extractAccessToken(JSONObject tokenJ) {
        if (Objects.isNull(tokenJ)) {
            return null;
        }
        String accessToken = tokenJ.getString("access_token");
        if (StringUtils.isNotEmpty(accessToken)) {
            Integer expiretime = tokenJ.getInteger("expires_in");
            if (Objects.nonNull(expiretime)) {
                if (expiretime > 10) {
                    stringRedisTemplate.opsForValue().set(NUONUO_INVOICE_ACCESS_TOKEN, accessToken, (expiretime - 10), TimeUnit.SECONDS);
                } else if (expiretime < 0) {
                    stringRedisTemplate.opsForValue().set(NUONUO_INVOICE_ACCESS_TOKEN, accessToken); // 永不过期
                } else {
                    log.warn("extractAccessToken有效时间太短, tokenJ={}", tokenJ);
                }
            } else {
                log.error("extractAccessToken没有过期时间, tokenJ={}", tokenJ);
            }
        }
        return accessToken;
    }


}
