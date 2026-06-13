package com.drstrong.health.third.party.tax.linlong.dto.request;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.annotation.JSONField;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.sleuth.utils.SpringContextUtil;
import com.drstrong.health.third.party.tax.linlong.properties.LinLongProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.Locale;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 16:56
 */
@Data
@Slf4j
@NoArgsConstructor
public class LinLongRequest implements Serializable {
    private static final long serialVersionUID = -7412016485189615609L;
    private String appId;

    private String url;

    @JSONField(serialize=false)
    private String appKey;

    private Map<String,Object> params;

    public LinLongRequest(String url, Map<String, Object> params) {
        this.url = url;
        this.params = params;
    }

    // 兼容三方只允许传大写的身份证信息
    public Map<String, Object> getParams() {
        if (MapUtil.isNotEmpty(params)) {
            Object idNo = params.get("idNo");
            if (null != idNo) {
                params.put("idNo", idNo.toString().toUpperCase(Locale.ROOT));
            }
        }
        return params;
    }

    public String getAppId() {
        try {
            return SpringContextUtil.getBean(LinLongProperties.class).getAppId();
        } catch (Exception e) {
            log.error("获取霖拢云AppId失败", e);
            throw new BusinessException(e);
        }
    }
    public String getAppKey() {
        try {
            return SpringContextUtil.getBean(LinLongProperties.class).getAppKey();
        } catch (Exception e) {
            log.error("获取霖拢云AppKey失败", e);
            throw new BusinessException(e);
        }
    }
}
