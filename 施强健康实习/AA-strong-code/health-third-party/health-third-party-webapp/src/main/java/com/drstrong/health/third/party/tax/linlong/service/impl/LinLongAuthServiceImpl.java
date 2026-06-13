package com.drstrong.health.third.party.tax.linlong.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.tax.linlong.dto.request.LinLongRequest;
import com.drstrong.health.third.party.tax.linlong.dto.response.LinLongResult;
import com.drstrong.health.third.party.tax.linlong.properties.LinLongProperties;
import com.drstrong.health.third.party.tax.linlong.cache.LinLongCacheManager;
import com.drstrong.health.third.party.service.IAuthService;
import com.drstrong.health.third.party.tax.linlong.utils.EncryptionUtils;
import com.drstrong.health.third.party.tax.linlong.utils.LinLongRequestUtils;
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
public class LinLongAuthServiceImpl implements IAuthService {
    @Resource
    private LinLongProperties linLongProperties;
    @Resource
    private LinLongCacheManager linLongCacheManager;
    @Resource
    private LinLongRequestUtils linLongRequestUtils;

    @Override
    public String getAccessToken() {
        String token = linLongCacheManager.getToken();
        return CharSequenceUtil.isNotEmpty(token) ? token : refreshToken();
    }

    @Override
    public String refreshToken() {
        LinLongRequest linLongRequest = new LinLongRequest();
        linLongRequest.setUrl(linLongProperties.getAuthUrl());
        TreeMap<String, Object> params = new TreeMap<>();
        String timeStamp = String.valueOf(System.currentTimeMillis());
        params.put("timeStamp", timeStamp);
        String signText = EncryptionUtils.encrypt(generatePlainText(timeStamp), linLongRequest.getAppKey());
        params.put("signature", signText);
        linLongRequest.setParams(params);

        LinLongResult<String> linLongResult = linLongRequestUtils.execute(linLongRequest, false);
        if (null != linLongResult && linLongResult.isSuccess()) {
            String token = linLongResult.getData();
            linLongCacheManager.setToken(token);
            return token;
        } else {
            throw new BusinessException("获取霖拢云AccessToken失败");
        }
    }

    public String generatePlainText(String timeStamp) {
        return CharSequenceUtil.trim(linLongProperties.getAppId()) + CharSequenceUtil.trim(linLongProperties.getAppKey()) + timeStamp;
    }
}
