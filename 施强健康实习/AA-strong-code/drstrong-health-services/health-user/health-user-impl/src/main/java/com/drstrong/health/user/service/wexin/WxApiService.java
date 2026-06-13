package com.drstrong.health.user.service.wexin;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.http.ContentType;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.AgencyIdEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.product.model.request.ByteUploadRequest;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.redis.utils.RedissLockUtil;
import com.drstrong.health.user.config.wx.WeChatConfig;
import com.drstrong.health.user.constants.WeChatCache;
import com.drstrong.health.user.enums.AgencyEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.feign.FileFeignClient;
import com.drstrong.health.user.properties.wx.WeChatMiniAppProperties;
import com.drstrong.health.user.properties.wx.WeChatProperties;
import com.drstrong.health.user.properties.wx.WeChatPropertiesTwo;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Mars
 * @description 微信api服务
 * @createDate 2021/8/27 10:36
 */
@Service
@Slf4j
public class WxApiService {

    private static final String GETWXACODEUNLIMIT = "https://api.weixin.qq.com/wxa/getwxacodeunlimit";

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private WeChatConfig weChatConfig;

    @Autowired
    private WxMaService wxMaService;

    @Resource
    FileFeignClient fileFeignClient;

    /**
     * @description: 获取Access token
     * @author: Mars
     * @date: 2021/8/27 10:37
     */
    public String getAccessToken(Integer agencyId, boolean isRefresh) {
        // 参数agencyId校验
        if (!AgencyEnum.HAINAN.getCode().equals(agencyId) && !AgencyEnum.TONGLU.getCode().equals(agencyId)) {
            log.error("getAccessToken出现参数错误，agencyId={}", agencyId);
            throw new BusinessException(ResultStatus.PARAM_ERROR.getMessage());
        }
        String appId = null;
        String appSecret = null;
        if (AgencyEnum.TONGLU.getCode().equals(agencyId)) {
            WeChatPropertiesTwo configPropertiesTwo = weChatConfig.pa2Properties();
            appId = configPropertiesTwo.getAppId();
            appSecret = configPropertiesTwo.getAppSecret();
        } else if (AgencyEnum.HAINAN.getCode().equals(agencyId)) {
            WeChatProperties configProperties = weChatConfig.paProperties();
            appId = configProperties.getAppId();
            appSecret = configProperties.getAppSecret();
        }

        if (StringUtils.isEmpty(appId) || StringUtils.isEmpty(appSecret)) {
            log.error("getAccessToken出现参数获取异常，appId={}, appSecret={}, agencyId={}", appId, appSecret, agencyId);
            throw new BusinessException("appId或appSecret参数获取异常");
        }

        // 先从缓存中获取
        String accessTokenCacheKey = WeChatCache.accessTokenKey(appId);
        String accessToken = (String) redisUtils.get(accessTokenCacheKey);
        if (isRefresh || Objects.isNull(accessToken)) {
            RLock lock = RedissLockUtil.lock(WeChatCache.accessTokenLockKey(appId));
            try {
                accessToken = getAccessToken(agencyId, isRefresh, appId, appSecret, accessTokenCacheKey);
            } finally {
                lock.unlock();
            }
        }
        return accessToken;
    }

    private String getAccessToken(Integer agencyId, boolean isRefresh, String appId, String appSecret, String accessTokenCacheKey) {
        if (isRefresh) {
            // 控制10秒内只能有一次请求进入调用微信获取新token方法，其他请求直接从缓存中获取
            if (RedissLockUtil.tryLock(WeChatCache.refreshAccessTokenLockKey(appId), 0, 10)) {
                return getAccessTokenByWx(agencyId, appId, appSecret, accessTokenCacheKey);
            }

            return (String) redisUtils.get(accessTokenCacheKey);
        }

        // 优先从缓存中获取accessToken
        Object accessTokenObj = redisUtils.get(accessTokenCacheKey);
        if (Objects.nonNull(accessTokenObj)) {
            return (String) accessTokenObj;
        }
        return getAccessTokenByWx(agencyId, appId, appSecret, accessTokenCacheKey);
    }

    private String getAccessTokenByWx(Integer agencyId, String appId, String appSecret, String accessTokenCacheKey) {
        JSONObject accessTokenJ = null;
        do {
            accessTokenJ = getAccessTokenFromWx(appId, appSecret);
        } while (accessTokenJ == null);

        String accessToken = accessTokenJ.getString("access_token");
        if (Objects.isNull(accessToken)) {
            log.error("getAccessToken微信获取accessToken失败，appId={}, appSecret={}, agencyId={}", appId, appSecret, agencyId);
            throw new BusinessException("微信获取accessToken失败");
        } else {
            // 加入缓存
            long expiresIn = accessTokenJ.getLongValue("expires_in");
            if (expiresIn > 0) {
                redisUtils.set(accessTokenCacheKey, accessToken, expiresIn - 120);
            }
        }
        return accessToken;
    }

    private static JSONObject getAccessTokenFromWx(String appId, String appSecret) {
        final String wxTokenUrl = "https://api.weixin.qq.com/cgi-bin/token";
        //可以单独传入http参数，这样参数会自动做URL编码，拼接在URL中
        HashMap<String, Object> paramMap = new HashMap<>();
        paramMap.put("grant_type", "client_credential");
        paramMap.put("appid", appId);
        paramMap.put("secret", appSecret);

        try {
            String wxTokenResult = HttpUtil.get(wxTokenUrl, paramMap);
            log.info("getAccessToken wxTokenResult={}", wxTokenResult);

            if (StringUtils.isNotEmpty(wxTokenResult)) {
                return JSON.parseObject(wxTokenResult);
            }
        } catch (Exception e) {
            log.error("通过微信API获取access_token失败，paramMap={}, msg={}", paramMap, e.getMessage());
        }

        return null;
    }

    /**
     * @description: 小程序端通过微信的授权码（jsCode）获取微信用户的unionid
     * @param: jsCode
     * @author: Mars
     * @date: 2021/9/6 16:09
     */
    public WxMaJscode2SessionResult getWxUnionId(String jsCode) {
        try {
            return wxMaService.jsCode2SessionInfo(jsCode);
        } catch (WxErrorException e) {
            e.printStackTrace();
            throw new BusinessException(ResultStatus.FAIL);
        }
    }

    /**
     * 获取职业女性小程序码
     *
     * @author liuqiuyi
     * @date 2025/5/15 15:13
     */
    public String getWeiXinLimitUrl(Long projectId, Long orgId) {
        // 1.获取accessToken,如果调用微信失败，重试一次，采用新的accessToken（因为测试环境出现过accessToken过期的问题，所以这里重试一次）
        String accessToken = getMiniAccessToken(AgencyIdEnum.TONG_LU.getCode(), false);
        Pair<Boolean, byte[]> pair = executeWx(accessToken, projectId, orgId);
        if (!pair.getKey()) {
            accessToken = getMiniAccessToken(AgencyIdEnum.TONG_LU.getCode(), true);
            pair = executeWx(accessToken, projectId, orgId);
            if (!pair.getKey()) {
                throw new BusinessException("调用微信获取小程序码失败");
            }
        }
        // 2.上传到file服务
        ByteUploadRequest build = ByteUploadRequest.builder()
                .type(20)
                .data(pair.getValue())
                .build();
        CommonResponse<List<String>> listCommonResponse = fileFeignClient.uploadWithByteFiles(build);
        if (Objects.isNull(listCommonResponse) || CollectionUtil.isEmpty(listCommonResponse.getData())) {
            log.error("微信小程序码上传file服务失败,返回值为:{}", JSONUtil.toJsonStr(listCommonResponse));
            throw new BusinessException("调用微信获取小程序码失败");
        }
        return listCommonResponse.getData().get(0);
    }

    /**
     * 获取小程序的accessToken
     *
     * @author liuqiuyi
     * @date 2025/5/20 16:20
     */
    public String getMiniAccessToken(Integer agencyId, boolean isRefresh) {
        WeChatMiniAppProperties weChatMiniAppProperties = weChatConfig.miniappProperties();
        String appId = weChatMiniAppProperties.getAppId();
        String appSecret = weChatMiniAppProperties.getAppSecret();
        if (StringUtils.isEmpty(appId) || StringUtils.isEmpty(appSecret)) {
            log.error("getMiniAccessToken出现参数获取异常，appId={}, appSecret={}, agencyId={}", appId, appSecret, agencyId);
            throw new BusinessException("appId或appSecret参数获取异常");
        }
        // 先从缓存中获取
        String accessTokenCacheKey = WeChatCache.accessTokenKey(appId);
        String accessToken = (String) redisUtils.get(accessTokenCacheKey);
        if (isRefresh || Objects.isNull(accessToken)) {
            RLock lock = RedissLockUtil.lock(WeChatCache.accessTokenLockKey(appId));
            try {
                accessToken = getAccessToken(agencyId, isRefresh, appId, appSecret, accessTokenCacheKey);
            } finally {
                lock.unlock();
            }
        }
        return accessToken;
    }

    private Pair<Boolean, byte[]> executeWx(String accessToken, Long projectId, Long orgId) {
        String url = GETWXACODEUNLIMIT + "?access_token=" + accessToken;
        // 2.组装参数
        HashMap<String, Object> paramMap = new HashMap<>(6);
        paramMap.put("page", "pages/clubMonitor/login/index");
        paramMap.put("scene", buildScene(projectId, orgId));
        paramMap.put("env_version", "release");
        paramMap.put("check_path", false);
        try {
            log.info("调用微信获取小程序码，url：{},参数为：{}", url, JSONUtil.toJsonStr(paramMap));
            HttpResponse httpResponse = HttpRequest.post(url)
                    .body(JSONUtil.toJsonStr(paramMap))
                    .header("Content-Type", "application/json")
                    .execute();
            if (!httpResponse.isOk()) {
                throw new BusinessException("调用微信获取小程序码失败");
            }
            // 判断返回值类型，如果是数据流则是正常返回的数据，如果是JSON则说明调用报错了
            Map<String, List<String>> responseHeadersMap = httpResponse.headers();
            if (CollectionUtil.isEmpty(responseHeadersMap) || !responseHeadersMap.containsKey(Header.CONTENT_TYPE.getValue())) {
                log.error("调用微信获取小程序码失败,返回值的响应头为：{}", JSONUtil.toJsonStr(responseHeadersMap));
                throw new BusinessException("调用微信获取小程序码失败");
            }
            List<String> headers = responseHeadersMap.get(Header.CONTENT_TYPE.getValue());
            boolean anyMatch = headers.stream().anyMatch(s -> s.contains(ContentType.JSON.getValue()));
            if (anyMatch) {
                log.error("调用微信获取小程序码失败,返回值的body为：{}", JSONUtil.toJsonStr(httpResponse.body()));
                return Pair.of(Boolean.FALSE, null);
            }
            return Pair.of(Boolean.TRUE, httpResponse.bodyBytes());
        } catch (Exception e) {
            log.error("调用微信获取小程序码失败", e);
            throw new BusinessException("调用微信获取小程序码失败");
        }
    }

    private String buildScene(Long projectId, Long orgId) {
        return "source=" + UcUserSourceEnum.WORKING_WOMEN_SOURCE.getValue() + "&act=" + projectId + "&org=" + orgId;
    }
}