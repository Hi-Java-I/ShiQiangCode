package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.LocalDateTimeConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class CmsOrderInfoExcel {

    @ColumnWidth(25)
    @ExcelProperty(value = "订单号")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("订单号")
    private String orderSn;

    @ColumnWidth(25)
    @ExcelProperty(value = "父订单号")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("父订单号")
    private String parentOrderSn;

    @ColumnWidth(25)
    @ExcelProperty(value = "处方ID")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("处方ID")
    private String businessId;

    @ColumnWidth(25)
    @ExcelProperty(value = "用户ID")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("用户ID")
    private Long userId;

    @ColumnWidth(25)
    @ExcelProperty(value = "收货人")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("收货人")
    private String receiverName;

    @ColumnWidth(25)
    @ExcelProperty(value = "收货人手机号")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("收货人手机号")
    private String receiverPhone;

    @ColumnWidth(25)
    @ExcelProperty(value = "医药费")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("医药费")
    private BigDecimal productTotalAmount;

    @ColumnWidth(25)
    @ExcelProperty(value = "运费")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("运费")
    private BigDecimal deliveryAmount;

//    @ColumnWidth(25)
//    @ExcelProperty(value = "优惠金额")
//    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
//    @ApiModelProperty("优惠金额")
//    private BigDecimal discountAmount;

    @ColumnWidth(25)
    @ExcelProperty(value = "实付")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("实付")
    private BigDecimal payTotalAmount;

    @ColumnWidth(25)
    @ExcelProperty(value = "店铺")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("店铺")
    private String storeName;

    @ColumnWidth(25)
    @ExcelProperty(value = "供应商")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("供应商")
    private String supplierName;

    @ColumnWidth(25)
    @ExcelProperty(value = "订单状态")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("订单状态")
    private String orderSubStatusName;

    @ColumnWidth(25)
    @ExcelProperty(value = "发票状态")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("发票状态")
    private String invoiceStatusName;

    @ColumnWidth(25)
    @ExcelProperty(value = "支付流水号")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ColumnWidth(25)
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("创建时间")
    private LocalDateTime orderCreateTime;

    @ColumnWidth(25)
    @ExcelProperty(value = "支付时间", converter = LocalDateTimeConverter.class)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("支付时间")
    private LocalDateTime paymentTime;

    @ColumnWidth(25)
    @ExcelProperty(value = "发货时间", converter = LocalDateTimeConverter.class)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("发货时间")
    private LocalDateTime deliveryTime;

    @ColumnWidth(25)
    @ExcelProperty(value = "实退金额")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("实退金额")
    private BigDecimal returnPrice;

    @ColumnWidth(25)
    @ExcelProperty(value = "退款时间", converter = LocalDateTimeConverter.class)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("退款时间")
    private LocalDateTime refundTime;

    @ColumnWidth(25)
    @ExcelProperty(value = "订单类型")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("订单类型")
    private String orderTypeName;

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
}
