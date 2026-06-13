package com.drstrong.health.third.party.supplier.zk.dto.request;

import cn.hutool.extra.spring.SpringUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.model.supplier.zb.enums.AgencyEnum;
import com.drstrong.health.third.party.supplier.zk.properties.ZkProperties;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.Map;
import java.util.Objects;

/**
 * 振康的请求参数封装
 *
 * @author liuqiuyi
 * @date 2023/7/12 11:12
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@Slf4j
public class ZkRequest implements Serializable {
    private static final long serialVersionUID = -7412016485189615609L;

    /**
     * zk的枚举类
     */
    private AgencyEnum agencyEnum;

    /**
     * 请求url
     */
    private String url;

    /**
     * 业务编码
     */
    private String businessSn;

    /**
     * 业务类型
     */
    private Integer businessType;

    /**
     * 请求参数
     */
    private Map<String, Object> params;

    /**
     * 请求超时时间(单位：毫秒)
     */
    @Builder.Default
    private Integer timeout = 10000;

    public Boolean isHaiNan() {
        return Objects.equals(agencyEnum, AgencyEnum.HAI_NAN);
    }

    public Boolean isTongLu() {
        return Objects.equals(agencyEnum, AgencyEnum.TONG_LU);
    }

    public String getCompanyCode() {
        ZkProperties zkProperties = getZkProperties();
        if (isTongLu()) {
            return zkProperties.getZkCompanyCodeTongLu();
        } else if (isHaiNan()) {
            return zkProperties.getZkCompanyCodeHaiNan();
        }
        throw new UnsupportedOperationException("暂无此供应商");
    }

    public String getAppKey() {
        ZkProperties zkProperties = getZkProperties();
        if (isTongLu()) {
            return zkProperties.getAppKeyTongLu();
        } else if (isHaiNan()) {
            return zkProperties.getAppKeyHaiNan();
        }
        throw new UnsupportedOperationException("暂无此供应商");
    }

    public String getAppSecret() {
        ZkProperties zkProperties = getZkProperties();
        if (isTongLu()) {
            return zkProperties.getAppSecretTongLu();
        } else if (isHaiNan()) {
            return zkProperties.getAppSecretHaiNan();
        }
        throw new UnsupportedOperationException("暂无此供应商");
    }

    public String getUrl() {
        ZkProperties zkProperties = getZkProperties();
        return zkProperties.getZkBaseUrl() + url;
    }

    public ZkProperties getZkProperties() {
        try {
            return SpringUtil.getBean(ZkProperties.class);
        } catch (Exception e) {
            log.error("获取振康基础配置失败", e);
            throw new BusinessException(e);
        }
    }
}
