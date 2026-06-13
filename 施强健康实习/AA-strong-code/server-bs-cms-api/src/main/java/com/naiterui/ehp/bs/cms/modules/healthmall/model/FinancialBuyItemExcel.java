package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelIgnore;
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
public class FinancialBuyItemExcel {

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

    @ApiModelProperty("药品单价")
    @ExcelProperty(value = "商品单价", converter = Scale2Converter.class)
    private BigDecimal productAmount;

    @ApiModelProperty("购买数量")
    @ExcelProperty(value = "购买数量", converter = Scale2Converter.class)
    private BigDecimal quantity;

    @ApiModelProperty("商品金额")
    @ExcelProperty(value = "商品金额", converter = Scale2Converter.class)
    private BigDecimal productTotalAmount;

    @ApiModelProperty("实付")
    @ExcelProperty(value = "实付", converter = Scale2Converter.class)
    private BigDecimal payAmount;

    @ApiModelProperty("实付单价")
    @ExcelIgnore
    private BigDecimal oneSkuPayAmount;

    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @ExcelProperty(value = "支付时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentTime;

    @ExcelProperty(value = "收款渠道", converter = PayChannelConverter.class)
    private Integer payChannel;

    @ExcelProperty(value = "流水号")
    @ColumnWidth(30)
    private String payTransactionId;

    @ApiModelProperty("发票编号")
    @ExcelProperty(value = "发票编号")
    private String invoiceNum;

    @ApiModelProperty("发货时间")
    @ExcelProperty(value = "发货时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryTime;

    @ExcelProperty(value = "订单状态")
    @ColumnWidth(30)
    private String orderSubStatusName;
}
