package com.drstrong.health.order.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description OrderAgreementDetailRequest
 * @since 2024/1/23
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("协定方订单明细查询请求体")
public class OrderAgreementDetailRequest extends PageRequestVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ApiModelProperty("处方方号")
    private String prescriptionNumber;

    @ApiModelProperty("处方名称")
    private String prescriptionName;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("中宝成品编码")
    private String zbProductCode;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("订单创建开始时间")
    private LocalDateTime orderCreateStartAt;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("订单创建结束时间")
    private LocalDateTime orderCreateEndAt;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("订单支付开始时间")
    private LocalDateTime orderPayStartAt;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("订单支付结束时间")
    private LocalDateTime orderPayEndAt;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("订单发货开始时间")
    private LocalDateTime orderDeliveryStartAt;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("订单发货结束时间")
    private LocalDateTime orderDeliveryEndAt;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("订单退款开始时间")
    private LocalDateTime orderRefundStartAt;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("订单退款结束时间")
    private LocalDateTime orderRefundEndAt;

}
