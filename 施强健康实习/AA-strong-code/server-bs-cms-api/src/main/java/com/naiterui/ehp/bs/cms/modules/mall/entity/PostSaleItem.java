package com.naiterui.ehp.bs.cms.modules.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * <pre>
 *   售后订单明细
 * </pre>
 *
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("e_postsale_order_item")
    public class PostSaleItem extends BaseEntity implements Serializable {

    /**
     * 订单ID
     */
    private Long salesId;
    /**
     * sku id
     */
    private Long skuId;
    /**
     * sku 名称
     */
    private String skuName;
    /**
     * 数量
     */
    private Integer quantity;
    /**
     * 售价
     */
    private Integer salePrice;
    /**
     * 退货数量
     */
    private Integer returnQuantity;
    /**
     * 退款金额
     */
    private Integer returnPrice;

}
