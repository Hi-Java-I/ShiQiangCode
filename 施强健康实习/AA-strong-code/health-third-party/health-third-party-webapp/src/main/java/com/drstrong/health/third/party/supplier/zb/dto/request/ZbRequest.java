package com.drstrong.health.third.party.supplier.zb.dto.request;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.sleuth.utils.SpringContextUtil;
import com.drstrong.health.third.party.model.supplier.zb.enums.ZbEnum;
import com.drstrong.health.third.party.supplier.zb.constants.ZbConstant;
import com.drstrong.health.third.party.supplier.zb.properties.ZbProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.Map;

@Data
@Slf4j
@NoArgsConstructor
public class ZbRequest implements Serializable {
    private static final long serialVersionUID = -7412016485189615609L;
    private Integer zbType;

    private String url;

    private String interType;

    private Integer businessType;

    private Map<String, Object> params;

    public ZbRequest(Integer zbType, String url, Map<String, Object> params) {
        this.zbType = zbType;
        this.url = url;
        this.params = params;
    }

    public ZbRequest(Integer zbType, String url, Integer businessType, Map<String, Object> params) {
        this.zbType = zbType;
        this.url = url;
        this.businessType = businessType;
        this.params = params;
    }

    public static ZbRequest buildDefaultGspRequest(String url, Map<String, Object> params) {
        ZbRequest zbRequest = new ZbRequest();
        zbRequest.setZbType(ZbEnum.GSP.getValue());
        zbRequest.setUrl(url);
        zbRequest.setParams(params);
        return zbRequest;
    }

    public String getAccessKey() {
        if (ZbEnum.isHainan(zbType)) {
            return getZbProperties().getHainanAccessKey();
        } else if (ZbEnum.isTongLu(zbType)) {
            return getZbProperties().getTongluAccessKey();
        } else if (ZbEnum.isGSP(zbType)) {
            return getZbProperties().getGspAccessKey();
        }
        throw new UnsupportedOperationException("暂无此供应商");
    }

    public String getBaseUrl() {
        if (ZbEnum.isHainan(zbType)) {
            return getZbProperties().getHainanBaseUrl();
        } else if (ZbEnum.isTongLu(zbType)) {
            return getZbProperties().getTongluBaseUrl();
        } else if (ZbEnum.isGSP(zbType)) {
            return getZbProperties().getGspBaseUrl();
        }
        throw new UnsupportedOperationException("暂无此供应商");
    }

    public String getUrl() {
        return getBaseUrl() + url;
    }

    public String getThirdUrl() {
        return getZbProperties().getGspThirdBaseUrl() + url;
    }

    public ZbProperties getZbProperties() {
        try {
            return SpringContextUtil.getBean(ZbProperties.class);
        } catch (Exception e) {
            log.error("获取中宝基础配置失败", e);
            throw new BusinessException(e);
        }
    }

    public String getInterType() {
        if (this.businessType == ZbConstant.send_third_order) {
            return "SellOrder";
        } else if (this.businessType == ZbConstant.send_third_postSale_order) {
            return "BackOrder";
        }
        return null;
    }
}
