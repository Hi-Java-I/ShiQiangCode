package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description OrderBaseInfoVO
 * @since 2024/6/4
 */
@Data
@ApiModel("订单列表对象VO")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderBaseInfoVO implements Serializable {

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("父订单编号")
    private String parentOrderSn;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("订单子状态")
    private Integer orderSubStatus;

    @ApiModelProperty("订单支付状态")
    private Integer payStatus;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ApiModelProperty("收款渠道")
    private Integer payChannel;

    @ApiModelProperty("实际支付金额")
    private Integer payTotalAmount;

    @ApiModelProperty("运费金额")
    private Integer deliveryAmount;

    @ApiModelProperty("订单商品总金额-商品优惠后的价格")
    private Integer productTotalAmount;

    @ApiModelProperty("订单商品总金额-商品优惠前的价格")
    private Integer originalTotalAmount;

    @ApiModelProperty("支付时间")
    private LocalDateTime paymentTime;

    @ApiModelProperty("发货时间")
    private LocalDateTime deliveryTime;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty("物流单号")
    private String deliveryId;

    @ApiModelProperty("收货人姓名")
    private String receiverName;

    @ApiModelProperty("收货人手机号")
    private String phone;

    @ApiModelProperty("处方ID")
    private String businessId;

    @ApiModelProperty("售后状态")
    private String postsaleStatus;

    @ApiModelProperty("退款金额")
    private String returnPrice;

    @ApiModelProperty("退款时间")
    private LocalDateTime refundAt;

    @ApiModelProperty("发票状态")
    private String invoiceStatus;

    @ApiModelProperty("记录总数")
    private Long totalCount;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;
}
