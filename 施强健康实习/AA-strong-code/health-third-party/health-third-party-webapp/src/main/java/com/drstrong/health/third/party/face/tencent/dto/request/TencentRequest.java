package com.drstrong.health.third.party.face.tencent.dto.request;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.sleuth.utils.SpringContextUtil;
import com.drstrong.health.third.party.face.tencent.properties.TencentProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;

import java.io.Serializable;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/2 15:26
 */
@Data
@Slf4j
@AllArgsConstructor
@NoArgsConstructor
public class TencentRequest implements Serializable {
    private static final long serialVersionUID = -4764803394449486624L;

    private String appId;

    private String version;

    private String nonce;

    private String sign;

    private String url;

    private Map<String,Object> params;

    private boolean isAppIdUnderLine = false;

    public TencentRequest(String url, Map<String, Object> params) {
        this.url = url;
        this.params = params;
    }

    public String getNonce() {
        if (CharSequenceUtil.isNotEmpty(nonce)) {
            return nonce;
        } else {
            String randomNonce = getRandomNonce();
            setNonce(randomNonce);
            return randomNonce;
        }
    }


    public String getAppId() {
        try {
            return SpringContextUtil.getBean(TencentProperties.class).getAppId();
        } catch (Exception e) {
            log.error("获取腾讯云AppId失败", e);
            throw new BusinessException(e);
        }
    }

    public String getVersion() {
        try {
            return SpringContextUtil.getBean(TencentProperties.class).getVersion();
        } catch (Exception e) {
            log.error("获取腾讯云Version失败", e);
            throw new BusinessException(e);
        }
    }

    private String getRandomNonce() {
        return RandomStringUtils.random(32, true, true);
    }
}
