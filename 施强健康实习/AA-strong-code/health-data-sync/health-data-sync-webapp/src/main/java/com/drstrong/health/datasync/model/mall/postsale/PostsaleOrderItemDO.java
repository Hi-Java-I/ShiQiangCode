package com.drstrong.health.datasync.model.mall.postsale;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("mall_postsale_order_item")
public class PostsaleOrderItemDO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.INPUT)
    private Long id;

    /**
     * 售后单主键ID
     */
    private Long postsaleId;

    /**
     * 售后单编号
     */
    @TableField(value = "mall_postsale_sn")
    private String postsaleSn;

    /**
     * 0商品，1药品；2中药
     * sku类型
     */
    private Integer productType;

    /**
     * sku_id
     */
    private Long skuId;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * SKU_SN
     */
    private String skuCode;

    /**
     * 规格值
     */
    private String packValue;

    /**
     * 购买数量 中药：贴数*每贴数数量 （毫克）西药：购买数量
     */
    private BigDecimal buyQuantity;

    /**
     * 售价(分)
     */
    private Integer salePrice;

    /**
     * SKU总价
     */
    private Integer realAmount;

    /**
     * 退货数量 中药：贴数*每贴数数量 （毫克）西药：购买数量
     */
    private BigDecimal returnQuantity;

    /**
     * 退款金额(分)
     */
    private Integer returnPrice;

    /**
     * 应退金额(分)
     */
    private Integer returnShould;

    /**
     * 1医生推荐 2自助购买
     */
    private Integer buyWay;

    /**
     * 处方类型，0：健康辅助方，1：西药处方，2：中药处方
     */
    private Integer businessType;

    /**
     * 中药处方/西药处方/健康辅助方id
     */
    private Long businessId;

    /**
     * 中药处方/西药处方/健康辅助方编号
     */
    private String businessSn;

    private Integer version;

    private Long createdBy;

    private LocalDateTime createdAt;

    private Long changedBy;

    private LocalDateTime changedAt;

    private Integer delFlag;
}
