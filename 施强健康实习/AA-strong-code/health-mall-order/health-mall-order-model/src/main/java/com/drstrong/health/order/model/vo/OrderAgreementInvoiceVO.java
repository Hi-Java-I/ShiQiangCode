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
@ApiModel("协定方发票查询VO")
public class OrderAgreementInvoiceVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("发票编号")
    private String invoiceSn;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("店铺名称")
    private String storeName;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ApiModelProperty("订单创建时间")
    private LocalDateTime orderCreateAt;

    @ApiModelProperty("发票类型")
    private Integer invoiceType;

    @ApiModelProperty("发票类型名称")
    private String invoiceTypeName;

    @ApiModelProperty("发票状态")
    private Integer invoiceStatus;

    @ApiModelProperty("发票状态名称")
    private String invoiceStatusName;

    @ApiModelProperty("发票总价")
    private String invoiceTotalAmount;

    @ApiModelProperty("药费")
    private String medicineFee;

    @ApiModelProperty("诊后病程服务费")
    private String postServiceFee;

    @ApiModelProperty("开票申请时间")
    private LocalDateTime invoiceCreateAt;

    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ApiModelProperty("方号")
    private String prescriptionNumber;

    @ApiModelProperty("协定方名称")
    private String prescriptionName;

    @ApiModelProperty("中宝成品编码")
    private String zbProductCode;

    @ApiModelProperty("开方数量")
    private Integer instanceNum;

    @ApiModelProperty("记录总数量")
    private Long totalCount;
}
