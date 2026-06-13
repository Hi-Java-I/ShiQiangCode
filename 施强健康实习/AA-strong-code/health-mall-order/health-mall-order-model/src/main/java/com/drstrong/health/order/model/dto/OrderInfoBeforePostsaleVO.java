package com.drstrong.health.order.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("订单信息-发起售后前")
public class OrderInfoBeforePostsaleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("订单Sn")
    private String orderSn;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("店铺")
    private String storeName;

    @ApiModelProperty("供应商Id")
    private Long supplierId;

    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ApiModelProperty("订单子状态")
    private Integer orderSubStatus;

    @ApiModelProperty("子订单状态名称")
    private String orderSubStatusName;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("订单类型名称")
    private String orderTypeName;

    @ApiModelProperty("实付金额")
    private BigDecimal payTotalAmount;

    @ApiModelProperty("实付邮费(元)")
    private BigDecimal freightReal;

    @ApiModelProperty("收件人")
    private String receiver;

    @ApiModelProperty("收件人联系电话")
    private String phone;

    @ApiModelProperty("商品明细")
    private List<OrderProductInfo> orderProductInfoList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("订单商品详情")
    public static class OrderProductInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("购买渠道")
        private Integer buyWay;

        @ApiModelProperty("购买渠道")
        private String buyWayName;

        @ApiModelProperty("处方编号")
        private String prescriptionSn;

        @ApiModelProperty("sku编号")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("规格")
        private String packValue;

        @ApiModelProperty("商品单价(元)-优惠前")
        private BigDecimal productAmount;

        @ApiModelProperty("商品单价(元)-优惠后")
        private BigDecimal oneSkuAmount;

        @ApiModelProperty("购买数量(中药g)")
        private BigDecimal buyQuantity;

        @ApiModelProperty("应该退货数量(中药g)")
        private BigDecimal returnQuantity;

        @ApiModelProperty("实付金额(元)")
        private BigDecimal payAmount;

        @ApiModelProperty("商品优惠信息")
        private String discountInfo;
    }
}
