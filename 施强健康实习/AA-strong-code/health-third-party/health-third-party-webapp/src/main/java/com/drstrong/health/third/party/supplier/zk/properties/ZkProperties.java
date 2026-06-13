package com.drstrong.health.third.party.supplier.zk.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * 振康的配置类
 *
 * @author liuqiuyi
 * @date 2023/7/12 13:57
 */
@Data
@Component
public class ZkProperties implements Serializable {

    @Value("${zk.baseUrl}")
    private String zkBaseUrl;

    @Value("${zk.companyCode}")
    private String zkCompanyCodeHaiNan;

    @Value("${zk.appKey}")
    private String appKeyHaiNan;

    @Value("${zk.appSecret}")
    private String appSecretHaiNan;

    @Value("${zk.companyCode.tl}")
    private String zkCompanyCodeTongLu;

    @Value("${zk.appKey.tl}")
    private String appKeyTongLu;

    @Value("${zk.appSecret.tl}")
    private String appSecretTongLu;

    /**
     * 获取库存
     */
    @Value("${api.getStore:/api/getStore}")
    private String apiGetStore;

    /**
     * 获取商品信息
     */
    @Value("${api.getGoodsInfo:/api/getGoodsInfo}")
    private String apiGetGoodsInfo;

    /**
     * 订单推送url
     */
    @Value("${api.addOrder:/api/addOrder}")
    private String sendOrderRequest;

    /**
     * 同步订单url
     */
    @Value("${get.order.list:/api/getLogisticsNumber}")
    private String orderList;

    /**
     * 取消订单url
     */
    @Value("${zk.cancel.order:/api/cancelOrder}")
    private String cancelOrder;
}
