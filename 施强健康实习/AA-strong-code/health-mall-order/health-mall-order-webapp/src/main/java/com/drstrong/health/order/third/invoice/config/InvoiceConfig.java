package com.drstrong.health.order.third.invoice.config;

import com.drstrong.health.order.third.invoice.properties.NuonuoInvoiceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @description: 发票配置信息
 * @author: Mars
 * @date: 2022/1/4 14:19
 */
@Configuration
public class InvoiceConfig {

    /**
     * 诺诺发票配置属性
     */
    @Bean
    @ConfigurationProperties(prefix = "invoice.nuonuo")
    public NuonuoInvoiceProperties nuonuoInvoiceProperties() {
        return new NuonuoInvoiceProperties();
    }

    /**
     * 诺诺发票配置属性,配置和b2c一致
     */
    @Bean(name = "hainanNuonuoInvoiceProperties")
    @ConfigurationProperties(prefix = "hainan.invoice.nuonuo")
    public NuonuoInvoiceProperties hainanNuonuoInvoiceProperties() {
        return new NuonuoInvoiceProperties();
    }
    /**
     * 诺诺发票配置属性,配置和b2c一致
     */
    @Bean(name = "tongluNuonuoInvoiceProperties")
    @ConfigurationProperties(prefix = "tonglu.invoice.nuonuo")
    public NuonuoInvoiceProperties tongluNuonuoInvoiceProperties() {
        return new NuonuoInvoiceProperties();
    }

}
