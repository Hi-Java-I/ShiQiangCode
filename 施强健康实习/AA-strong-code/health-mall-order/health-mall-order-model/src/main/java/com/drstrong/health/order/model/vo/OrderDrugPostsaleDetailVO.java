package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description OrderDrugDetailVO
 * @since 2023/12/15
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "药品售后明细")
@Data
public class OrderDrugPostsaleDetailVO implements Serializable {

    private static final long serialVersionUID = 1965125238050057446L;

    @ApiModelProperty("售后单号")
    private String postsaleSn;

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("sku名称")
    private String skuName;

    @ApiModelProperty("后台分类ID")
    private Long backCategoryId;

    @ApiModelProperty("后台品类")
    private String backCategoryName;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("店铺名称")
    private String storeName;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("订单类型")
    private String orderTypeName;

    @ApiModelProperty("实付单价")
    private String oneSkuPayAmount;

    @ApiModelProperty("实付总价")
    private String payTotalAmount;

    @ApiModelProperty("退货数量")
    private BigDecimal returnQuantity;

    @ApiModelProperty("应退金额")
    private String returnShouldAmount;

    @ApiModelProperty("实退金额")
    private String returnAmount;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("售后创建时间")
    private LocalDateTime postsaleCreatedAt;

    @ApiModelProperty(value = "订单支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    private LocalDateTime orderPayTime;

    @ApiModelProperty("收款渠道")
    private Integer payChannelType;

    @ApiModelProperty("收款渠道")
    private String payChannelTypeName;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("售后退款时间")
    private LocalDateTime refundAt;

    @ApiModelProperty(value = "订单发货时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    private LocalDateTime sendTime;

    @ApiModelProperty(value = "退货时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    private LocalDateTime returnedTime;

    @ApiModelProperty(value = "订单售后状态")
    private Integer postsaleStatus;

    @ApiModelProperty(value = "订单售后状态")
    private String postsaleStatusStr;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("应退商品新药费(元)")
    private String returnShouldMedicineFee;

    @ApiModelProperty("实退商品新药费(元)")
    private String returnMedicineFee;

    @ApiModelProperty("应退诊后病程服务费(元)")
    private String returnShouldPostServiceFee;

    @ApiModelProperty("实退诊后病程服务费(元)")
    private String returnPostServiceFee;
}
