package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;

import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.LocalDateTimeConverter;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.Scale2Converter;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.Scale4Converter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author JiaoYuSheng
 * @date 2022-01-07 09:36
 * @program server-bs-cms-api
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class PostsaleExcel {

    @ColumnWidth(30)
    @ExcelProperty(value = "售后订单号")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String postsaleSn;

    @ColumnWidth(30)
    @ExcelProperty(value = "订单号")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String orderSn;

    @ColumnWidth(30)
    @HeadFontStyle(color = Font.COLOR_RED)
    @ExcelProperty(value = "店铺")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String storeName;

    @ExcelProperty(value = "供应商")
    @HeadFontStyle(color = Font.COLOR_RED)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String supplierName;
    /**
     * 退款方式
     * 1、微信 2、宁波
     * {@link com.drstrong.health.postsale.constants.PostsaleConstants}
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "收款渠道")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String payChannelName;

    @ColumnWidth(40)
    @ExcelProperty(value = "流水号")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String payTransactionId;

    @ColumnWidth(20)
    @ExcelProperty(value = "联系人")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String receiver;

    @ColumnWidth(20)
    @ExcelProperty(value = "联系方式")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String phone;

    @ColumnWidth(15)
    @ExcelProperty(value = "订单类型")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String orderTypeName;

    @ColumnWidth(15)
    @ExcelProperty(value = "售后类型")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String postsaleTypeName;

    @ColumnWidth(10)
    @ExcelProperty(value = "应退总金额（元）" , converter = Scale2Converter.class)
    @HeadFontStyle(color = Font.COLOR_RED)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private BigDecimal returnShouldSumPrice;

    @ColumnWidth(10)
    @ExcelProperty(value = "实退总金额（元）", converter = Scale2Converter.class)
    @HeadFontStyle(color = Font.COLOR_RED)

    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private BigDecimal returnSumPrice;

    @ColumnWidth(15)
    @ExcelProperty(value = "售后状态")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String postsaleStatusName;

    @ColumnWidth(15)
    @ExcelProperty(value = "售后原因")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String startReasonContent;

    @ColumnWidth(40)
    @HeadFontStyle(color = Font.COLOR_RED)
    @ExcelProperty(value = "售后备注")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String startReasonRemark = "";

    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("创建时间")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private LocalDateTime createdAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "退款时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("退款时间")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private LocalDateTime refundAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "退货时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("退货时间")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private LocalDateTime returnedAt;

    @ColumnWidth(15)
    @ExcelProperty(value = "退款方式")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String refundMethodName;

    @ColumnWidth(20)
    @ExcelProperty(value = "药品名称")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String skuName;

    @ColumnWidth(15)
    @ExcelProperty(value = "退货数量", converter = Scale4Converter.class)
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private BigDecimal returnQuantity;

    @ColumnWidth(15)
    @ExcelProperty(value = "商品单价", converter = Scale2Converter.class)
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private BigDecimal salePrice;

    @ColumnWidth(10)
    @HeadFontStyle(color = Font.COLOR_RED)
    @ExcelProperty(value = "应退金额（元）", converter = Scale2Converter.class)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private BigDecimal returnShould;

    @ColumnWidth(10)
    @HeadFontStyle(color = Font.COLOR_RED)
    @ExcelProperty(value = "实退金额（元）", converter = Scale2Converter.class)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private BigDecimal returnPrice;

    @ColumnWidth(40)
    @ExcelProperty(value = "收货备注")
    @HeadFontStyle(color = Font.COLOR_RED)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String receiptReasonRemark = "";

    @ColumnWidth(40)
    @ExcelProperty(value = "退款备注")
    @HeadFontStyle(color = Font.COLOR_RED)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String refundReasonRemark = "";


    @ColumnWidth(40)
    @ExcelProperty(value = "取消售后备注")
    @HeadFontStyle(color = Font.COLOR_RED)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String cancelReasonRemark = "";

    @ColumnWidth(15)
    @ExcelProperty(value = "取消原因")
    @HeadFontStyle(color = Font.COLOR_RED)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String cancelReasonContent = "";

    @ColumnWidth(20)
    @ExcelProperty(value = "发起人")
    @HeadFontStyle(color = Font.COLOR_RED)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private String handleUserName = "";
}
