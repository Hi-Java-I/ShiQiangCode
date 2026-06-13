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
 * @description OrderAgreementDetailVO
 * @since 2024/1/23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("协定方订单明细VO")
public class OrderAgreementDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ApiModelProperty("处方方号")
    private String prescriptionNumber;

    @ApiModelProperty("处方名称")
    private String prescriptionName;

    @ApiModelProperty("中宝成品编码")
    private String zbProductCode;

    @ApiModelProperty("处方剂型")
    private Integer dosageType;

    @ApiModelProperty("处方剂型名称")
    private String dosageTypeName;

    @ApiModelProperty("开方数量")
    private Integer instanceNum;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("店铺名称")
    private String storeName;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ApiModelProperty("单个价格")
    private String singleAmount;

    @ApiModelProperty("商品总价")
    private String totalAmount;

    @ApiModelProperty("药费单价")
    private String medicineFee;

    @ApiModelProperty("药费总价")
    private String totalMedicineFee;

    @ApiModelProperty("诊后病程服务费")
    private String postServiceFee;

    @ApiModelProperty("实付总价")
    private String payTotalAmount;

    @ApiModelProperty("实付单价")
    private String paySingleAmount;

    @ApiModelProperty("运费")
    private String deliveryAmount;

    @ApiModelProperty("实付金额")
    private String payAmount;

    @ApiModelProperty("订单创建时间")
    private LocalDateTime orderCreateAt;

    @ApiModelProperty("收款渠道")
    private Integer payChannel;

    @ApiModelProperty("收款渠道名称")
    private String payChannelName;

    @ApiModelProperty("流水号")
    private String payTransactionId;

    @ApiModelProperty("订单支付时间")
    private LocalDateTime orderPayAt;

    @ApiModelProperty("订单发货时间")
    private LocalDateTime orderDeliveryAt;

    @ApiModelProperty("运费实退金额(元)")
    private String freightReturnAmount;

    @ApiModelProperty("订单售后状态")
    private String postsaleStatus;

    @ApiModelProperty("退款金额")
    private String returnAmount;

    @ApiModelProperty("订单退款时间")
    private LocalDateTime orderRefundAt;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("订单子状态")
    private Integer orderSubStatus;

    @ApiModelProperty("订单状态名称")
    private String orderStatusName;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("记录总数量")
    private Long totalCount;
}
