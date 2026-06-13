package com.naiterui.ehp.bs.cms.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotNull;

/**
 * @author lsx
 * @projectName bs-b2c
 * @desc TODO
 * @createTime 2022/03/14 17:59
 * @since TODO
 */
@Component
@ConfigurationProperties(prefix = "datamoveconfig")
@Validated
@Data
public class DataMoveConfigProperties {

    /**
     * 双写开关
     */
    @NotNull
    private Boolean write_on;

    /**
     * 读库切换
     */
    @NotNull
    private Boolean read_on;

    /**
     * 订单物流表数据处理最大订单ID
     */
    @NotNull
    private Long max_route_orderId;

    /**
     * 订单日志表数据处理最大订单ID
     */
    @NotNull
    private Long max_log_orderId;
}
