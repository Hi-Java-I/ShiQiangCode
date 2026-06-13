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
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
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
public class OrderDrugPostsaleDetailExcelVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ColumnWidth(20)
    @ExcelProperty(value = "售后单号")
    @ApiModelProperty("售后单号")
    private String postsaleSn;

    @ColumnWidth(30)
    @ExcelProperty(value = "订单号")
    @ApiModelProperty("订单号")
    private String orderSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "SKU编码")
    @ApiModelProperty("sku编码")
    private String skuCode;

    @ColumnWidth(35)
    @ExcelProperty(value = "SKU名称")
    @ApiModelProperty("sku名称")
    private String skuName;

    @ColumnWidth(30)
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
    @ExcelProperty(value = "实付总价")
    @ApiModelProperty("实付总价")
    private String payTotalAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "实付单价")
    @ApiModelProperty("实付单价")
    private String oneSkuPayAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "退货数量")
    @ApiModelProperty("退货数量")
    private BigDecimal returnQuantity;

    @ColumnWidth(20)
    @ExcelProperty(value = "应退金额")
    @ApiModelProperty("应退金额")
    private String returnShouldAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "应退药费")
    @ApiModelProperty("应退药费")
    private String returnShouldMedicineFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "应退诊后病程服务费")
    @ApiModelProperty("应退诊后病程服务费")
    private String returnShouldPostServiceFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "实退金额")
    @ApiModelProperty("实退金额")
    private String returnAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "实退药费")
    @ApiModelProperty("实退药费")
    private String returnMedicineFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "实退诊后病程服务费")
    @ApiModelProperty("实退诊后病程服务费")
    private String returnPostServiceFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("售后创建时间")
    private LocalDateTime postsaleCreatedAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "支付时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty(value = "订单支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    private LocalDateTime orderPayTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "收款渠道")
    @ApiModelProperty("收款渠道")
    private String payChannelTypeName;

    @ColumnWidth(40)
    @ExcelProperty(value = "流水号")
    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ColumnWidth(20)
    @ExcelProperty(value = "退款时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("售后退款时间")
    private LocalDateTime refundAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "发货时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty(value = "订单发货时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    private LocalDateTime sendTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "退货时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty(value = "退货时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    private LocalDateTime returnedTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "售后状态")
    @ApiModelProperty(value = "售后状态")
    private String postsaleStatusStr;
}
