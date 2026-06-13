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
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description OrderInvoiceDetailVO
 * @since 2024/5/28
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class OrderInvoiceDetailExcelVO implements Serializable {

    private static final long serialVersionUID = 1L;
    @ColumnWidth(35)
    @ExcelProperty(value = "发票编号")
    @ApiModelProperty("发票编号")
    private String invoiceSn;

    @ColumnWidth(35)
    @ExcelProperty(value = "订单号")
    @ApiModelProperty("订单编号")
    private String orderSn;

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
    @ExcelProperty(value = "订单创建时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("订单创建时间")
    private LocalDateTime orderCreatedAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "发票类型")
    @ApiModelProperty("发票类型")
    private String invoiceTypeName;

    @ColumnWidth(20)
    @ExcelProperty(value = "发票状态")
    @ApiModelProperty("发票状态")
    private String invoiceStatusName;

    @ColumnWidth(20)
    @ExcelProperty(value = "发票总金额")
    @ApiModelProperty("发票总金额")
    private String invoiceTotalAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "开票申请时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("开票申请时间")
    private LocalDateTime issueTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "SKU编码")
    @ApiModelProperty("sku编码")
    private String skuCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "供应商编码")
    @ApiModelProperty("供应商sku编码")
    private String goodsCode;

    @ColumnWidth(35)
    @ExcelProperty(value = "SKU名称")
    @ApiModelProperty("sku名称")
    private String skuName;

    @ColumnWidth(20)
    @ExcelProperty(value = "数量")
    @ApiModelProperty("数量")
    private Long quantity;

    @ColumnWidth(20)
    @ExcelProperty(value = "药费总价")
    @ApiModelProperty("药费总价")
    private String medicineFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "诊后病程服务费")
    @ApiModelProperty("诊后病程服务费")
    private String postServiceFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "实付总价")
    @ApiModelProperty("实付金额")
    private String skuPayAmount;
}
