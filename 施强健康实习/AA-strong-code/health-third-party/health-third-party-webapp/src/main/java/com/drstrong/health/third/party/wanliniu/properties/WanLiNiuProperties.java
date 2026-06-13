package com.drstrong.health.third.party.wanliniu.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description WanLiNiuProperties
 * @since 2025/7/7
 */
@Data
@Component
public class WanLiNiuProperties implements Serializable {

    @Value("${wanliniu.appKey:T3472022159}")
    private String appKey;

    @Value("${wanliniu.secret:c877b5a5142f93ef1d935737bce956cc}")
    private String secret;

    @Value("${wanliniu.baseUrl:https://open-api.hupun.com/api}")
    private String baseUrl;

    @Value("${wanliniu.queryOrder:/erp/opentrade/list/trades}")
    private String queryOrderUrl;

    @Value("${wanliniu.queryOrder:/erp/open/return/order/list}")
    private String queryPostSaleUrl;

    @Value("${wanliniu.addErpSaleStock:/erp/sale/stock/in/add}")
    private String addErpSaleStock;

    public String getQueryOrderUrl() {
        return baseUrl + queryOrderUrl;
    }

    public String getQueryPostSaleUrl() {
        return baseUrl + queryPostSaleUrl;
    }

    public String getAddErpSaleStock() {
        return baseUrl + addErpSaleStock;
    }
}
