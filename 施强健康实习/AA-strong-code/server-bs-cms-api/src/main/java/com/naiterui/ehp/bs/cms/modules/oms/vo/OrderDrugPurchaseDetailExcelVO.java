package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.LocalDateTimeConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description OrderDrugDetailVO
 * @since 2023/12/15
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class OrderDrugPurchaseDetailExcelVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ColumnWidth(30)
    @ExcelProperty(value = "订单号")
    @ApiModelProperty("订单号")
    private String orderSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "SKU编号")
    @ApiModelProperty("SKU编码")
    private String skuCode;

    @ColumnWidth(35)
    @ExcelProperty(value = "SKU名称")
    @ApiModelProperty("sku名称")
    private String skuName;

    @ColumnWidth(35)
    @ExcelProperty(value = "后台品类")
    @ApiModelProperty("后台品类")
    private String backCategoryName;

    @ColumnWidth(25)
    @ExcelProperty(value = "医生ID")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ColumnWidth(25)
    @ExcelProperty(value = "医生姓名")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ColumnWidth(25)
    @ExcelProperty(value = "店铺")
    @ApiModelProperty("店铺名称")
    private String storeName;

    @ColumnWidth(20)
    @ExcelProperty(value = "供应商")
    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单类型")
    @ApiModelProperty("订单类型")
    private String orderTypeName;

    @ColumnWidth(20)
    @ExcelProperty(value = "药品单价")
    @ApiModelProperty("商品单价(优惠前)")
    private String productAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "优惠单价")
    @ApiModelProperty("优惠单价")
    private String discountAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "药费单价")
    @ApiModelProperty("药费单价")
    private String medicineFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "购买数量")
    @ApiModelProperty("购买数量")
    private Long buyQuantity;

    @ColumnWidth(20)
    @ExcelProperty(value = "商品金额")
    @ApiModelProperty("商品金额(优惠前)")
    private String productTotalAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "优惠总价")
    @ApiModelProperty("优惠总价")
    private String discountTotalAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "诊后病程服务费")
    @ApiModelProperty("诊后病程服务费")
    private String postServiceFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "实付总价")
    @ApiModelProperty("实付总价")
    private String payTotalAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "实付单价")
    @ApiModelProperty("实付单价")
    private String oneSkuPayAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    private LocalDateTime orderCreatedTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "支付时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderPayTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "收款渠道")
    @ApiModelProperty("收款渠道")
    private String payChannelTypeName;

    @ColumnWidth(40)
    @ExcelProperty(value = "流水号")
    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ColumnWidth(30)
    @ExcelProperty(value = "发票编号")
    @ApiModelProperty("发票编号")
    private String invoiceCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "发货时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("发货时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryTime;

    @ColumnWidth(25)
    @ExcelProperty(value = "订单状态")
    @ApiModelProperty("订单状态名称")
    private String orderStatusName;

}
