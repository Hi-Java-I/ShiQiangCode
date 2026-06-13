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
 * @description OrderFreightIncomeDetailVO
 * @since 2023/12/21
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class OrderFreightPostsaleDetailExcelVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ColumnWidth(20)
    @ExcelProperty(value = "售后单号")
    @ApiModelProperty("售后单号")
    private String postsaleSn;

    @ColumnWidth(30)
    @ExcelProperty(value = "订单号")
    @ApiModelProperty("订单号")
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
    @ExcelProperty(value = "实付运费")
    @ApiModelProperty("运费金额(元)")
    private String freightPayAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "应退运费")
    @ApiModelProperty("运费金额(元)")
    private String freightShouldReturnAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "实退运费")
    @ApiModelProperty("运费实退金额(元)")
    private String freightReturnAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "支付时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @ApiModelProperty("支付时间")
    private LocalDateTime payTime;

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
    @ApiModelProperty("退款时间")
    private LocalDateTime refundAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "售后状态")
    @ApiModelProperty("售后状态")
    private String postsaleStatusName;
}
