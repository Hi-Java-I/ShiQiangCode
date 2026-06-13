package com.drstrong.health.order.model.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.drstrong.health.order.handler.OrderDiscountInfoTypeHandler;
import com.drstrong.health.order.model.entity.OrderItemDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @description: 提供售后-商品明细
 * @Author: JiaoYuSheng
 * @Date: 2021-12-16 14:45
 * @program health-mall-postsale
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDTO implements Serializable {

    private static final long serialVersionUID = -1873518274397914586L;

    @ApiModelProperty("1医生推荐 2自助购买")
    private Integer buyWay;

    @ApiModelProperty("处方类型，1：西药处方，2：中药处方 ,3：健康辅助方,21:协定方   如果是问诊费等虚拟商品,可能为空")
    private Integer businessType;

    @ApiModelProperty("中药处方/西药处方/健康辅助方id")
    private Long businessId;

    @ApiModelProperty("中药处方/西药处方/健康辅助方编号")
    private String businessSn;

    private String orderSn;

    @ApiModelProperty("SKU_SN")
    private String skuCode;

    @ApiModelProperty("SKU名称")
    private String skuName;

    @ApiModelProperty("SKU-ID")
    private Long skuId;

    @ApiModelProperty("sku类型")
    private Integer productType;

    @ApiModelProperty("规格值")
    private String packValue;

    @ApiModelProperty("商品单价（元）")
    private BigDecimal salePrice;

    @ApiModelProperty("实付单价（元）")
    private BigDecimal skuRealPrice;

    @ApiModelProperty("购买数量 中药：贴数*每贴数数量 （毫克）西药：购买数量")
    private BigDecimal buyQuantity;

    @ApiModelProperty("西药：该商品经过优惠后的分解金额  中药：SKU总价")
    private BigDecimal realAmount;

    /**
     * 商品活动信息
     */
    @TableField(value = "discount_info", typeHandler = OrderDiscountInfoTypeHandler.class)
    private OrderItemDO.OrderDiscountInfo discountInfo;

    @ApiModelProperty("sku优惠信息")
    private String activityInfo;

    private Integer rx;

    private String imageUrl;
}
