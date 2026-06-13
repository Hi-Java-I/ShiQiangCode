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
 * @description OrderInvoiceDetailVO
 * @since 2024/5/28
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "发票列表明细")
@Data
public class OrderInvoiceDetailVO implements Serializable {

    private static final long serialVersionUID = 1965125238050057446L;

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

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("订单类型")
    private String orderTypeName;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("订单创建时间")
    private LocalDateTime orderCreatedAt;

    @ApiModelProperty("发票类型")
    private Integer invoiceType;

    @ApiModelProperty("发票类型")
    private String invoiceTypeName;

    @ApiModelProperty("发票状态")
    private Integer invoiceStatus;

    @ApiModelProperty("发票状态")
    private String invoiceStatusName;

    @ApiModelProperty("发票总金额")
    private String invoiceTotalAmount;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("开票申请时间")
    private LocalDateTime issueTime;

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("处方ID")
    private Long businessId;

    @ApiModelProperty("供应商sku编码")
    private String goodsCode;

    @ApiModelProperty("sku名称")
    private String skuName;

    @ApiModelProperty("数量")
    private Long quantity;

    @ApiModelProperty("药费")
    private String medicineFee;

    @ApiModelProperty("诊后病程服务费")
    private String postServiceFee;

    @ApiModelProperty("实付金额")
    private String skuPayAmount;
}
