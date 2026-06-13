package com.naiterui.ehp.bs.jinshuju.properties;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

/**
 * @author gaoliangliang
 */
@Data
@ConfigurationProperties(prefix = "jinshuju")
public class JinshujuProperties {

    List<JinshujuConfig> configs;

    @Data
    public static class JinshujuConfig {
        /**
         * 金数据账号标识
         */
        private String uid;
        /**
         * 金数据 apikey
         */
        private String apikey;
        /**
         * 金数据 apisecret
         */
        private String apisecret;
        /**
         * 金数据 业务域名
         */
        private String apidomain;
        /**
         * 金数据 表单问题缓存时效（秒）
         */
        private int cacheExpire = 24 * 60 * 60;
    }
}
