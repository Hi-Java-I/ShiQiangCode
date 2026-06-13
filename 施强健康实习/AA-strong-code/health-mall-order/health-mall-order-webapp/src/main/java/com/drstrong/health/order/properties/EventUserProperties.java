package com.drstrong.health.order.properties;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/8 20:41
 */
@Component
@Slf4j
@Data
public class EventUserProperties {

    @Value("${event.user.doctor.name:医生}")
    private String doctor;

    @Value("${event.user.assistant.name:BD}")
    private String assistant;

    @Value("${event.user.property.owner.name:产权人产权收益}")
    private String property;

    @Value("${event.user.property.sale.owner.name:产权人销售收益}")
    private String propertySale;

    @Value("${event.user.non.property.owner.name:非产权人销售收益}")
    private String nonProperty;

    public List<String> basicPolicyConfiguration() {
        return Arrays.asList(doctor, assistant);
    }

}
