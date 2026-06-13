package com.drstrong.health.third.party.push.getui.dto.request;

import com.alibaba.fastjson.annotation.JSONField;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.sleuth.utils.SpringContextUtil;
import com.drstrong.health.third.party.push.getui.properties.GeTuiProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 16:56
 */
@Data
@Slf4j
@NoArgsConstructor
public class GeTuiRequest implements Serializable {
    private static final long serialVersionUID = -7412016485189615609L;
    private String appId;

    private String url;

    @JSONField(serialize=false)
    private String appKey;

    private Map<String,Object> params;

    public GeTuiRequest(String url, Map<String, Object> params) {
        this.url = url;
        this.params = params;
    }

    public String getAppId() {
        try {
            return SpringContextUtil.getBean(GeTuiProperties.class).getAppId();
        } catch (Exception e) {
            log.error("获取个推AppId失败", e);
            throw new BusinessException(e);
        }
    }
    public String getAppKey() {
        try {
            return SpringContextUtil.getBean(GeTuiProperties.class).getAppKey();
        } catch (Exception e) {
            log.error("获取个推AppKey失败", e);
            throw new BusinessException(e);
        }
    }
}
