package com.drstrong.health.user.properties.strong;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author Mars
 * @description 施强用户中台
 * @createDate 2021/8/30 15:22
 */
@Component
@Slf4j
public class StrongAccountProperties implements InitializingBean {

    //请求域名
    @Value("${strong-account.schema}")
    private String schema;

    //请求域名
    @Value("${strong-account.host}")
    private String host;

    public static String SCHEMA;
    public static String HOST;

    @Override
    public void afterPropertiesSet() throws Exception {
        SCHEMA = schema;
        HOST = host;
    }

    public static String getUrl(String path) {
        return SCHEMA + HOST + path;
    }
}
