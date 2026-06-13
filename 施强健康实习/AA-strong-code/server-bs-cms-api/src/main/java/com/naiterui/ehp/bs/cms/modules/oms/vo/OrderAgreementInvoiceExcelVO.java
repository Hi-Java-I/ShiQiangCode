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
 * @description OrderAgreementDetailExcelVO
 * @since 2024/1/29
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class OrderAgreementInvoiceExcelVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ColumnWidth(20)
    @ExcelProperty(value = "发票编号")
    @ApiModelProperty("发票编号")
    private String invoiceSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单号")
    @ApiModelProperty("订单编号")
    private String orderSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "店铺")
    @ApiModelProperty("店铺名称")
    private String storeName;

    @ColumnWidth(20)
    @ExcelProperty(value = "供应商")
    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单创建时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("订单创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "发票类型")
    @ApiModelProperty("发票类型名称")
    private String invoiceTypeName;

    @ColumnWidth(20)
    @ExcelProperty(value = "发票状态")
    @ApiModelProperty("发票状态名称")
    private String invoiceStatusName;

    @ColumnWidth(20)
    @ExcelProperty(value = "发票总金额")
    @ApiModelProperty("发票总价")
    private String invoiceTotalAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "药费")
    @ApiModelProperty("药费")
    private String medicineFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "诊后病程服务费")
    @ApiModelProperty("诊后病程服务费")
    private String postServiceFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "开票申请时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("开票申请时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime invoiceCreateAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "处方编号")
    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "方号")
    @ApiModelProperty("方号")
    private String prescriptionNumber;

    @ColumnWidth(20)
    @ExcelProperty(value = "协定方名称")
    @ApiModelProperty("协定方名称")
    private String prescriptionName;

    @ColumnWidth(20)
    @ExcelProperty(value = "中宝成品编码")
    @ApiModelProperty("中宝成品编码")
    private String zbProductCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "开方数量")
    @ApiModelProperty("开方数量")
    private Integer instanceNum;
}
