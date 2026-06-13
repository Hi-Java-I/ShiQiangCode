package com.drstrong.health.order.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description ThirdPostSaleOrderDO
 * @since 2025/7/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("third_oms_order_item")
public class ThirdOmsOrderItemDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * skuID
     */
    private String skuId;

    /**
     * sku编码
     */
    private String skuCode;

    /**
     * 商品skuName
     */
    private String skuName;

    /**
     * 商品图片: 第一张
     */
    private String masterImageUrl;

    /**
     * 售价
     */
    private Long productAmount;

    /**
     * 购买数量
     */
    private Integer quantity;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private Long createdBy;

    @TableField(value = "changed_at", fill = FieldFill.INSERT_UPDATE)
    @Builder.Default
    private LocalDateTime changedAt = LocalDateTime.now();

    @TableField(value = "changed_by", fill = FieldFill.INSERT_UPDATE)
    private Long changedBy;

    @Builder.Default
    private Boolean delFlag = Boolean.FALSE;
}
