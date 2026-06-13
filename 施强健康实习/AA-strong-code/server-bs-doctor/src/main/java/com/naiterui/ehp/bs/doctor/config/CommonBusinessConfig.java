package com.naiterui.ehp.bs.doctor.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 通用业务配置项
 *
 * @author liuqiuyi
 * @date 2025/12/15 16:32
 */
@Configuration
@Getter
@Setter
public class CommonBusinessConfig {
    /**
     * 医生端首页五项数据查询的 mock 参数,如果为 true 的情况下,则使用 mock 数据
     */
    @Value("${five.data.mock:false}")
    private Boolean fiveDataMockFlag;
}
