package com.drstrong.health.order.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author huangpeng
 * @description OrderAgreementInvoiceRequest
 * @since 2024/1/23
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("财务发票明细请求体")
public class OrderInvoiceDetailRequest extends PageRequestVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("发票编号")
    private String invoiceSn;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("sku名称")
    private String skuName;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty("发票类型")
    private Integer invoiceType;

    @ApiModelProperty("发票状态")
    private Integer invoiceStatus;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("订单创建开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateStartTime;

    @ApiModelProperty("订单创建结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateEndTime;

    @ApiModelProperty("开票申请开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime invoiceStartTime;

    @ApiModelProperty("开票申请结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime invoiceEndTime;
}
