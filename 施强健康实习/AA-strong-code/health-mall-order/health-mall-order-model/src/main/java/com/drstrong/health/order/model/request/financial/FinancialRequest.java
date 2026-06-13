package com.drstrong.health.order.model.request.financial;

import com.drstrong.health.order.model.request.PageRequestVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import springfox.documentation.annotations.ApiIgnore;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collection;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FinancialRequest  extends PageRequestVO implements Serializable {

    private static final long serialVersionUID = -8329003894462186952L;

    private Collection<String> orderSns;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("sku编号")
    private String skuCode;

    @ApiModelProperty("sku名称")
    private String skuName;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ApiModelProperty("店铺 id")
    private Long storeId;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty("收款渠道：1：微信，2，宁波银行")
    private Integer payChannel;

    @ApiModelProperty("订单创建开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateStartTime;

    @ApiModelProperty("订单创建结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateEndTime;

    @ApiModelProperty("支付开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payStartTime;

    @ApiModelProperty("支付结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payEndTime;

    @ApiModelProperty("发货开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryStartTime;

    @ApiModelProperty("发货结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryEndTime;
}
