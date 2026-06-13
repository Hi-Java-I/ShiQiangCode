package com.drstrong.health.third.party.supplier.yt.dto.request;

import cn.hutool.extra.spring.SpringUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.model.supplier.zb.enums.AgencyEnum;
import com.drstrong.health.third.party.supplier.yt.properties.YtProperties;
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
 * 英特的请求参数封装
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
public class YtRequest implements Serializable {
    private static final long serialVersionUID = -7412016485189615609L;

    /**
     * yt的枚举类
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

    public String getUser() {
        YtProperties ytProperties = getYtProperties();
        if (isTongLu()) {
            return ytProperties.getUserTl();
        } else if (isHaiNan()) {
            return ytProperties.getUserHn();
        }
        throw new UnsupportedOperationException("暂无此供应商");
    }

    public String getPassword() {
        YtProperties ytProperties = getYtProperties();
        if (isTongLu()) {
            return ytProperties.getPasswordTl();
        } else if (isHaiNan()) {
            return ytProperties.getPasswordHn();
        }
        throw new UnsupportedOperationException("暂无此供应商");
    }

    public String getOrganization() {
        YtProperties ytProperties = getYtProperties();
        if (isTongLu()) {
            return ytProperties.getOrganizationTl();
        } else if (isHaiNan()) {
            return ytProperties.getOrganizationHn();
        }
        throw new UnsupportedOperationException("暂无此供应商");
    }

    public String getHospitalName() {
        if (isTongLu()) {
            return "桐庐施强医院有限公司";
        } else if (isHaiNan()) {
            return "海南施强互联网医院有限公司";
        }
        throw new UnsupportedOperationException("暂无此供应商");
    }

    public String getUrl() {
        YtProperties ytProperties = getYtProperties();
        return ytProperties.getYtBaseUrl2() + url;
    }

    public YtProperties getYtProperties() {
        try {
            return SpringUtil.getBean(YtProperties.class);
        } catch (Exception e) {
            log.error("获取英特基础配置失败", e);
            throw new BusinessException(e);
        }
    }
}
