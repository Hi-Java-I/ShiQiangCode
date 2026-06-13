package com.drstrong.health.order.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @description: 提供售后-子订单
 * @Author: JiaoYuSheng
 * @Date: 2021-12-16 16:03
 * @program health-mall-postsale
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderDTO {

    @ApiModelProperty("orderId")
    private Long orderId;

    @ApiModelProperty("订单子状态")
    private Integer orderSubStatus;

    @ApiModelProperty("订单Sn")
    private String orderSn;

    @ApiModelProperty("虚拟订单号")
    private String combineOrderSn;

    @ApiModelProperty("父订单SN")
    private String parentOrderSn;

    @ApiModelProperty("下单用户ID")
    private Long userId;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("订单类型名称")
    private String orderTypeName;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("店铺ID")
    private String storeName;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty("供应商Name")
    private String supplierName;

    @ApiModelProperty("实付邮费（元）")
    private BigDecimal freightReal;

    @ApiModelProperty("收件人")
    private String receiver;

    @ApiModelProperty("收件人联系电话")
    private String phone;

    @ApiModelProperty("收款渠道 1：微信 2宁波银行 默认为1，微信")
    private Integer payChannel;

    @ApiModelProperty("支付方式  1、微信 ")
    private Integer payType;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ApiModelProperty("实付金额")
    private BigDecimal payTotalAmount;

    @ApiModelProperty("子订单状态名称")
    private String orderSubStatusName;

    @ApiModelProperty("商品明细")
    private List<OrderItemDTO> orderItems;

    private Long businessId;

}
