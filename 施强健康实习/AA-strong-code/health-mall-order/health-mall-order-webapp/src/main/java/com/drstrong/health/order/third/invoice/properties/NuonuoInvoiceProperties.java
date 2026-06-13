package com.drstrong.health.order.third.invoice.properties;

import lombok.Data;

/**
 * 诺诺发票配置信息
 */
@Data
public class NuonuoInvoiceProperties {

    private String appKey;

    private String appSecret;

    private String h5appSecret;

    private String saoMaS;

    /**
     * 销售方税号
     */
    private String taxnum;

    /**
     * 开票人名称
     */
    private String clerk;

    /**
     * 销售方地址
     */
    private String salerAddress;

    /**
     * 销售方电话
     */
    private String salerTel;

    /**
     * 回调地址
     */
    private String callBackUrl;

//    /**
//     * 中药蓝票回调地址
//     */
//    private String blueCallBackUrl;
//
//    /**
//     * 中药红票回调地址
//     */
//    private String redCallBackUrl;

    /**
     * 测试环境token
     */
    private String testToken;

}
