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
 * @description OrderAgreementDetailVO
 * @since 2024/1/23
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class OrderAgreementDetailExcelVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ColumnWidth(30)
    @ExcelProperty(value = "订单编号")
    @ApiModelProperty("订单编号")
    private String orderSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "处方编号")
    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "方号")
    @ApiModelProperty("处方方号")
    private String prescriptionNumber;

    @ColumnWidth(20)
    @ExcelProperty(value = "医生ID")
    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ColumnWidth(20)
    @ExcelProperty(value = "医生姓名")
    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ColumnWidth(30)
    @ExcelProperty(value = "协定方名称")
    @ApiModelProperty("处方名称")
    private String prescriptionName;

    @ColumnWidth(20)
    @ExcelProperty(value = "中宝成品编码")
    @ApiModelProperty("中宝成品编码")
    private String zbProductCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "处方剂型")
    @ApiModelProperty("处方剂型名称")
    private String dosageTypeName;

    @ColumnWidth(20)
    @ExcelProperty(value = "处方数量")
    @ApiModelProperty("开方数量")
    private Integer instanceNum;

    @ColumnWidth(25)
    @ExcelProperty(value = "店铺")
    @ApiModelProperty("店铺名称")
    private String storeName;

    @ColumnWidth(20)
    @ExcelProperty(value = "供应商")
    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ColumnWidth(20)
    @ExcelProperty(value = "商品单价")
    @ApiModelProperty("单个价格")
    private String singleAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "商品总价")
    @ApiModelProperty("商品总价")
    private String totalAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "药费单价")
    @ApiModelProperty("药费单价")
    private String medicineFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "药费总价")
    @ApiModelProperty("药费总价")
    private String totalMedicineFee;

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
    private String paySingleAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "运费")
    @ApiModelProperty("运费")
    private String deliveryAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单实付金额")
    @ApiModelProperty("实付金额")
    private String payAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单创建时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("订单创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "收款渠道")
    @ApiModelProperty("收款渠道名称")
    private String payChannelName;

    @ColumnWidth(40)
    @ExcelProperty(value = "流水号")
    @ApiModelProperty("流水号")
    private String payTransactionId;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单支付时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("订单支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderPayAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单发货时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("订单发货时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderDeliveryAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "实退运费")
    @ApiModelProperty("运费实退金额(元)")
    private String freightReturnAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单退款金额")
    @ApiModelProperty("退款金额")
    private String returnAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单退款时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("订单退款时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderRefundAt;

    @ColumnWidth(25)
    @ExcelProperty(value = "订单状态")
    @ApiModelProperty("订单状态名称")
    private String orderStatusName;
}

