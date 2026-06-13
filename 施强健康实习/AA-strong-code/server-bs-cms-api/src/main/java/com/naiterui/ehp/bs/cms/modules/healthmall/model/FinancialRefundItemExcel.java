package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@ColumnWidth(20)
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FinancialRefundItemExcel {

    @ExcelProperty(value = "售后单号")
    private String postsaleSn;

    @ExcelProperty(value = "订单号")
    @ColumnWidth(30)
    private String orderSn;
    @ColumnWidth(30)
    @ApiModelProperty("SKU编码")
    @ExcelProperty(value = "SKU编码")
    private String skuCode;

    @ApiModelProperty("sku名称")
    @ExcelProperty(value = "sku名称")
    private String skuName;

    @ExcelProperty(value = "店铺")
    @ColumnWidth(30)
    private String storeName;

    @ExcelProperty(value = "供应商")
    private String supplierName;

    @ExcelProperty(value = "商品单价", converter = Scale2Converter.class)
    @ApiModelProperty("商品单价")
    private BigDecimal salePrice;

    @ExcelProperty(value = "退货数量", converter = Scale4Converter.class)
    @ApiModelProperty("退货数量")
    private BigDecimal returnQuantity;

    @ExcelProperty(value = "应退金额", converter = Scale2Converter.class)
    @ApiModelProperty("应退金额")
    private BigDecimal returnShould;

    @ExcelProperty(value = "实退金额", converter = Scale2Converter.class)
    @ApiModelProperty("实退金额")
    private BigDecimal returnPrice;

    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @ExcelProperty(value = "支付时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentTime;

    @ExcelProperty(value = "收款渠道", converter = PayChannelConverter.class)
    private Integer payChannel;

    @ExcelProperty(value = "流水号")
    @ColumnWidth(30)
    private String payTransactionId;

    @ExcelProperty(value = "退款时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("退款时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundAt;

    @ExcelProperty(value = "发货时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("发货时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryTime;

    @ApiModelProperty("退货时间")
    @ExcelProperty(value = "退货时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime returnedAt;

    @ExcelProperty(value = "售后状态", converter = PostsaleStatusConverter.class)
    @ApiModelProperty("售后状态")
    private Integer postsaleStatus;


}
