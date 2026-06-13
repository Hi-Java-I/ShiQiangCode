package com.naiterui.ehp.bs.recommend.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 健康商城相关的配置集合
 *
 * @author liuqiuyi
 * @date 2023/8/25 10:17
 */
@Data
@Configuration
public class HealthMallConfig {
    @Value("${recommend.add.mall.cart:false}")
    private Boolean recommendAddToMallCart;
}
