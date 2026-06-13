package com.drstrong.health.datasync.config;

public class DsName {
    /**
     * 施强健康生产环境EHP
     */
    public static final String EHP = "master";
    /**
     * 海南服务器监管平台库存
     */
    public static final String NM_EHP = "slave_1";
    /**
     * 海南服务器EHP
     */
    public static final String HAI_NAN_EHP = "slave_2";
    /**
     * 海南服务器EHP备份库
     */
    public static final String HAI_NAN_EHP_COPY = "slave_3";
    /**
     * 商城的 order 服务
     */
    public static final String MALL_ORDER = "mall_order";

    /**
     * 商城的 postsale 服务
     */
    public static final String MALL_POSTSALE = "mall_postsale";

    /**
     * 商城的 payment 服务
     */
    public static final String MALL_PAYMENT = "mall_payment";

    /**
     * 商城的 order 服务
     */
    public static final String MALL_PRODUCT = "mall_product";

    /**
     * 商城的 ware 服务
     */
    public static final String MALL_WARE = "mall_ware";

    /**
     * 老的CMS库，查询cms操作人的
     */
    public static final String CMS = "cms";
}
