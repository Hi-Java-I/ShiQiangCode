package com.drstrong.health.third.party.supplier.yt.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * 英特的配置类
 *
 * @author liuqiuyi
 * @date 2023/7/12 13:57
 */
@Data
@Component
public class YtProperties implements Serializable {

    @Value("${yt.pharmacy.token}")
    private String ytTokenKeyPre;

    @Value("${yt.baseUrl2}")
    private String ytBaseUrl2;

    @Value("${yt.user}")
    private String userHn;

    @Value("${yt.password}")
    private String passwordHn;

    @Value("${yt.organization}")
    private String organizationHn;

    @Value("${yt.user.tl}")
    private String userTl;

    @Value("${yt.password.tl}")
    private String passwordTl;

    @Value("${yt.organization.tl}")
    private String organizationTl;

    /**
     * 获取token
     */
    @Value("${authentication.token:/ws/universal/authentication/token}")
    private String authenticationToken;

    /**
     * 获取库存
     */
    @Value("${stock.price.list:/ws/sqs/getStockAndPriceList}")
    private String getStockAndPriceList;

    /**
     * 订单推送
     */
    @Value("${send.order.request:/ws/sqs/digit}")
    private String sendOrderRequest;

    /**
     * 同步订单
     */
    @Value("${get.order.list:/ws/sqs/getLogistics}")
    private String orderList;
}
