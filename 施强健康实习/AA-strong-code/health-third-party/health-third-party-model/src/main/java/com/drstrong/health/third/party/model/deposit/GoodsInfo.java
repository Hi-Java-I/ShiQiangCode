package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description GoodsInfo
 * @since 2023/9/8
 */
@Data
public class GoodsInfo implements Serializable {

    private static final long serialVersionUID = -2337283379786313453L;

    /**
     * 商品id
     */
    private String goodsId;
    /**
     * 商品数量
     */
    private String goodsNum;
    /**
     * 价格
     */
    private String goodsPrice;
    /**
     * 订单明细ID
     */
    private String orderItemId;
}
