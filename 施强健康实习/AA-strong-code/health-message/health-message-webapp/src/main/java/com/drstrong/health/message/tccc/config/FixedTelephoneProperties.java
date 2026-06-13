package com.drstrong.health.message.tccc.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 杭州电信固话号码，客服手机号申请运营商白名单时，需要此信息。
 *
 * @author lx
 * @date 2023/2/14 15:42
 */
@Component
@Data
@ConfigurationProperties(prefix = "tccc.fixed")
public class FixedTelephoneProperties {

    private String[] telephones;
}
