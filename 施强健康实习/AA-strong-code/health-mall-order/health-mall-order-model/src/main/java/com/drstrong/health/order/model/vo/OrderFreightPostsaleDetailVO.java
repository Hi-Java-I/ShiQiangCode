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
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description OrderFreightIncomeDetailVO
 * @since 2023/12/21
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "订单运费售后明细")
@Data
public class OrderFreightPostsaleDetailVO implements Serializable {

    @ApiModelProperty("售后单号")
    private String postsaleSn;

    @ApiModelProperty("订单号")
    private String orderSn;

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

    @ApiModelProperty("运费金额(元)")
    private String freightPayAmount;

    @ApiModelProperty("运费金额(元)")
    private String freightShouldReturnAmount;

    @ApiModelProperty("运费实退金额(元)")
    private String freightReturnAmount;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty("订单支付状态")
    private Integer payStatus;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("支付时间")
    private LocalDateTime payTime;

    @ApiModelProperty("收款渠道")
    private Integer payChannelType;

    @ApiModelProperty("收款渠道")
    private String payChannelTypeName;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("退款时间")
    private LocalDateTime refundAt;

    @ApiModelProperty("售后状态")
    private Integer postsaleStatus;

    @ApiModelProperty("售后状态")
    private String postsaleStatusName;

    @ApiModelProperty("记录总数")
    private Long totalCount;
}
