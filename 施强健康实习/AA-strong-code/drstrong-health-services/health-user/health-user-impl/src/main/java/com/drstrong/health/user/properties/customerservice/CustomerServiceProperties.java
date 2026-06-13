package com.drstrong.health.user.properties.customerservice;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/10 15:18
 */
@Data
@Component
public class CustomerServiceProperties {
    @Value("${health.customer.service.mobile:0571-29603333}")
    private String customerServiceMobile;
}
