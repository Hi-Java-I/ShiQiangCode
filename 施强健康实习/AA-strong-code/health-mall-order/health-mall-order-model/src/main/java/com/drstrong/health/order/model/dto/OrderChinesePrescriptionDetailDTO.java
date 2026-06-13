package com.drstrong.health.order.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName: OrderChinesePrescriptionInfoDTO
 * @Author:zkp
 * @Description: 订单处方详情快照
 * @Date:Create in 14:33 2022/11/16
 * @version: v2.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderChinesePrescriptionDetailDTO implements Serializable {

    private static final long serialVersionUID = -8665286749940781886L;


    /**
     * orderSn
     */
    private String orderSn;


    /**
     * 对于medicationId，处方 medicationDetail 的 id
     */
    private Long productId;

    /**
     * 商品code
     */
    private String skuCode;

    /**
     * 商品skuName
     */
    private String skuName;

    /**
     * sku的类型：0商品，1药品；2中药
     */
    private Integer productType;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 售价
     */
    private Integer productAmount;
    /**
     * 不含运费，商品经过优惠后(目前没有优惠券，就是售价)的实付价格（分）,中药——数量*每克单价；西药——数量*单价
     */
    private Integer payAmount;


    /**
     * 购买数量，中药=贴数*每贴数量，西药=西药购买数量
     */
    private Integer quantity;

}
