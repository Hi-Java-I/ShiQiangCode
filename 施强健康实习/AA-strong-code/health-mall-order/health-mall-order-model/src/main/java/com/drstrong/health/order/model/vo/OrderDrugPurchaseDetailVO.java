package com.drstrong.health.order.model.vo;

import com.drstrong.health.order.model.entity.OrderItemDO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
@ApiModel(description = "药品购买明细")
@Data
public class OrderDrugPurchaseDetailVO implements Serializable {

    private static final long serialVersionUID = 1965125238050057446L;

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("处方ID")
    private Long businessId;

    @ApiModelProperty("处方编号")
    private String businessSn;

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

    @ApiModelProperty("商品单价(优惠前)")
    private String productAmount;

    @ApiModelProperty("优惠单价")
    private String discountAmount;

    @ApiModelProperty("药费单价")
    private String medicineFee;

    @ApiModelProperty("购买数量")
    private BigDecimal buyQuantity;

    @ApiModelProperty("商品金额(优惠前)")
    private String productTotalAmount;

    @ApiModelProperty("优惠总额")
    private String discountTotalAmount;

    @ApiModelProperty("诊后病程服务费")
    private String postServiceFee;

    @ApiModelProperty("实付单价")
    private String oneSkuPayAmount;

    @ApiModelProperty("实付总价")
    private String payTotalAmount;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    private LocalDateTime orderCreatedTime;

    @ApiModelProperty("订单支付状态")
    private Integer payStatus;

    @ApiModelProperty("支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderPayTime;

    @ApiModelProperty("收款渠道")
    private Integer payChannelType;

    @ApiModelProperty("收款渠道")
    private String payChannelTypeName;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ApiModelProperty("发票编号")
    private String invoiceCode;

    @ApiModelProperty("物流单号")
    private String deliveryId;

    @ApiModelProperty("发货时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryTime;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("订单子状态")
    private Integer orderSubStatus;

    @ApiModelProperty("订单状态名称")
    private String orderStatusName;

    @ApiModelProperty("商品优惠信息")
    private OrderItemDO.OrderDiscountInfo discountInfo;

    @ApiModelProperty("记录总数")
    private Long totalCount;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;
}
