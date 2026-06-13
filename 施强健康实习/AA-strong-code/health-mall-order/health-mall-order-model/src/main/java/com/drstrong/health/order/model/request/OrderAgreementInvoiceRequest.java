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
@ApiModel("协定方发票请求体")
public class OrderAgreementInvoiceRequest extends PageRequestVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("发票编号")
    private String invoiceSn;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("方号")
    private String prescriptionNumber;

    @ApiModelProperty("处方名称")
    private String prescriptionName;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty("发票类型")
    private Integer invoiceType;

    @ApiModelProperty("发票状态")
    private Integer invoiceStatus;

    @ApiModelProperty("订单创建开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateStartAt;

    @ApiModelProperty("订单创建结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateEndAt;

    @ApiModelProperty("开票申请开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderInvoiceStartAt;

    @ApiModelProperty("开票申请结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderInvoiceEndAt;

    @ApiModelProperty("处方编号集合")
    private List<String> prescriptionSnList;

}
