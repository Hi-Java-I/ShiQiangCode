package com.drstrong.health.order.model.response.financial;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
@Data
@ApiModel("财务报表")
public class FinancialResponse {
    @ApiModelProperty("订单编号")
    private String orderSn;
    @ApiModelProperty("店铺 id")
    private Long storeId;
    @ApiModelProperty("店铺名称")
    private String storeName;
    @ApiModelProperty("供应商ID")
    private Long supplierId;
    @ApiModelProperty("供应商Name")
    private String supplierName;
    @ApiModelProperty("创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @ApiModelProperty("支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentTime;
    @ApiModelProperty("收款渠道：1：微信，2，宁波银行")
    private Integer payChannel;
    @ApiModelProperty("支付流水号")
    private String payTransactionId;
    @ApiModelProperty("订单状态")
    private Integer orderStatus;
    @ApiModelProperty("子订单状态")
    private Integer orderSubStatus;
    @ApiModelProperty("子订单状态名称")
    private String orderSubStatusName;
    @ApiModelProperty("发货时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryTime;
}
