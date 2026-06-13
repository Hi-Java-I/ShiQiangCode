package com.drstrong.health.order.config;

import com.drstrong.health.order.model.deposit.LogisticsCompanyBO;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author lsx
 * @projectName bs-b2c
 * @createTime 2022/03/14 17:59
 */
@Component
@ConfigurationProperties(prefix = "logistic")
@Data
public class LogisticsCompanyProperties {

   private List<LogisticsCompanyBO> companys;
}
