/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.bs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 调用B2C医生推荐(附带第一个订单)实体
 * @author fangguanhong
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class DrRecomVO implements java.io.Serializable {
    private static final long serialVersionUID = -3216433611188974162L;

    /**
     * 订单ID：<code>id</code>
     */
    @JsonProperty
    private Long id;
    /**
     * 下单日期：<code>date</code>
     */
    @JsonProperty
    private String date;
    /**
     * 订单号：<code>orderSn</code>
     */
    @JsonProperty("order_sn")
    private String orderSn;
    /**
     * 订单状态：<code>orderStatus</code>
     */
    @JsonProperty("order_status")
    private String orderStatus;
    /**
     * 订单包含的商品数量：<code>orderGoodsNumber</code>
     */
    @JsonProperty("order_goods_number")
    private String orderGoodsNumber;
    /**
     * 推荐id：<code>recommendId</code>
     */
    @JsonProperty("recommend_id")
    private String recommendId;

    /**
     * @return Long 取得域 id 的方法。
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id 对域 id 的设置方法.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return String 取得域 date 的方法。
     */
    public String getDate() {
        return date;
    }

    /**
     * @param date 对域 date 的设置方法.
     */
    public void setDate(String date) {
        this.date = date;
    }

    /**
     * @return String 取得域 orderSn 的方法。
     */
    public String getOrderSn() {
        return orderSn;
    }

    /**
     * @param orderSn 对域 orderSn 的设置方法.
     */
    public void setOrderSn(String orderSn) {
        this.orderSn = orderSn;
    }

    /**
     * @return String 取得域 orderStatus 的方法。
     */
    public String getOrderStatus() {
        return orderStatus;
    }

    /**
     * @param orderStatus 对域 orderStatus 的设置方法.
     */
    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    /**
     * @return String 取得域 orderGoodsNumber 的方法。
     */
    public String getOrderGoodsNumber() {
        return orderGoodsNumber;
    }

    /**
     * @param orderGoodsNumber 对域 orderGoodsNumber 的设置方法.
     */
    public void setOrderGoodsNumber(String orderGoodsNumber) {
        this.orderGoodsNumber = orderGoodsNumber;
    }

    public String getRecommendId() {
        return recommendId;
    }

    public void setRecommendId(String recommendId) {
        this.recommendId = recommendId;
    }
}
