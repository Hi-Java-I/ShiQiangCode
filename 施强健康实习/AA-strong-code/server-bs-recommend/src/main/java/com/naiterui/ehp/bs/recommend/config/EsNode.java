package com.naiterui.ehp.bs.recommend.config;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * <pre>
 * </pre>
 *
 * @author guoyongxiang
 * @date 2018/9/7 12:36
 * @since 1.0.0
 */
public class EsNode {

    /**
     * IP地址
     */
    private String ip;
    /**
     * 端口
     */
    private Integer port;

    public String getIp() {
        return this.ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public Integer getPort() {
        return this.port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
