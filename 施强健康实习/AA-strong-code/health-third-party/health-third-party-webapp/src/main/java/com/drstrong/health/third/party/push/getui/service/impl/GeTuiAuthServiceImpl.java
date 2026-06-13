package com.drstrong.health.third.party.push.getui.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.crypto.digest.DigestAlgorithm;
import cn.hutool.crypto.digest.Digester;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.model.push.getui.request.SingleCidRequest;
import com.drstrong.health.third.party.model.push.getui.response.AuthResponse;
import com.drstrong.health.third.party.push.getui.cache.GeTuiCacheManager;
import com.drstrong.health.third.party.push.getui.dto.GeTuiResult;
import com.drstrong.health.third.party.push.getui.dto.request.GeTuiRequest;
import com.drstrong.health.third.party.push.getui.properties.GeTuiProperties;
import com.drstrong.health.third.party.push.getui.utils.GeTuiRequestUtils;
import com.drstrong.health.third.party.service.IAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.TreeMap;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/14 20:52
 */
@Service
@Slf4j
public class GeTuiAuthServiceImpl implements IAuthService {
    @Resource
    private GeTuiProperties geTuiProperties;
    @Resource
    private GeTuiCacheManager geTuiCacheManager;
    @Resource
    private GeTuiRequestUtils geTuiRequestUtils;

    @Override
    public String getAccessToken() {
        String token = geTuiCacheManager.getToken();
        return CharSequenceUtil.isNotEmpty(token) ? token : refreshToken();
    }

    @Override
    public String refreshToken() {
        GeTuiRequest geTuiRequest = new GeTuiRequest();
        geTuiRequest.setUrl(geTuiProperties.getAuthUrl());
        TreeMap<String, Object> params = new TreeMap<>();
        String timeStamp = String.valueOf(System.currentTimeMillis());
        String signText = new Digester(DigestAlgorithm.SHA256).digestHex(generatePlainText(timeStamp));
        params.put("sign", signText);
        params.put("timestamp", timeStamp);
        params.put("appkey", geTuiProperties.getAppKey());
        geTuiRequest.setParams(params);

        GeTuiResult<AuthResponse> geTuiResult = geTuiRequestUtils.execute(geTuiRequest, false, AuthResponse.class);
        if (null != geTuiResult && geTuiResult.isSuccess()) {
            String token = geTuiResult.getData().getToken();
            geTuiCacheManager.setToken(token);
            return token;
        } else {
            throw new BusinessException("获取个推AccessToken失败");
        }
    }

    public String generatePlainText(String timeStamp) {
        return CharSequenceUtil.trim(geTuiProperties.getAppKey()) + timeStamp + CharSequenceUtil.trim(geTuiProperties.getMasterSecret());
    }
}
