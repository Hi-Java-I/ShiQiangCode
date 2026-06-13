package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.LocalDateTimeConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description CMSPostsaleInfoVO
 * @since 2024/3/24
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class CMSPostsaleInfoExcel implements Serializable {

    private static final long serialVersionUID = 1764458108160775474L;

    @ColumnWidth(30)
    @ExcelProperty(value = "售后订单号")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty(value = "售后订单号")
    private String postsaleSn;

    @ColumnWidth(30)
    @ExcelProperty(value = "订单号")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty(value = "订单号")
    private String orderSn;

    @ColumnWidth(30)
    @ExcelProperty(value = "店铺")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("店铺")
    private String storeName;

    @ColumnWidth(30)
    @ExcelProperty(value = "供应商")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("供应商")
    private String supplierName;

    @ColumnWidth(30)
    @ExcelProperty(value = "收款渠道")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("收款渠道")
    private String payChannelName;

    @ColumnWidth(30)
    @ExcelProperty(value = "流水号")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("流水号")
    private String payTransactionId;

    @ColumnWidth(30)
    @ExcelProperty(value = "联系人")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("联系人")
    private String receiver;

    @ColumnWidth(30)
    @ExcelProperty(value = "联系方式")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("联系方式")
    private String phone;

    @ColumnWidth(30)
    @ExcelProperty(value = "订单类型名称")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("订单类型名称")
    private String orderTypeName;

    @ColumnWidth(30)
    @ExcelProperty(value = "售后类型")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("售后类型")
    private String postsaleTypeName;

    @ColumnWidth(30)
    @ExcelProperty(value = "应退总金额(元)")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("应退总金额(元)")
    private BigDecimal returnShould;

    @ColumnWidth(30)
    @ExcelProperty(value = "实退总金额(元)")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("实退总金额(元)")
    private BigDecimal returnPrice;

    @ColumnWidth(30)
    @ExcelProperty(value = "售后状态")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("售后状态")
    private String postsaleStatusName;

    @ColumnWidth(30)
    @ExcelProperty(value = "售后原因")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("售后原因")
    private String startPostsaleReason;

    @ColumnWidth(30)
    @ExcelProperty(value = "售后备注")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("售后备注")
    private String startPostsaleRemark;

    @ColumnWidth(30)
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ColumnWidth(30)
    @ExcelProperty(value = "退款时间", converter = LocalDateTimeConverter.class)
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("退款时间")
    private LocalDateTime refundAt;

    @ColumnWidth(30)
    @ExcelProperty(value = "退货时间", converter = LocalDateTimeConverter.class)
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("退货时间")
    private LocalDateTime returnedAt;

    @ColumnWidth(30)
    @ExcelProperty(value = "退款方式")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("退款方式")
    private String refundMethodName;

    @ColumnWidth(30)
    @ExcelProperty(value = "药品名称")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("药品名称")
    private String skuName;

    @ColumnWidth(30)
    @ExcelProperty(value = "退货数量")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("退货数量")
    private BigDecimal returnQuantity;

    @ColumnWidth(30)
    @ExcelProperty(value = "商品单价")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("商品单价")
    private BigDecimal salePrice;

    @ColumnWidth(30)
    @ExcelProperty(value = "应退金额(元)")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("应退金额(元)")
    private BigDecimal itemReturnShould;

    @ColumnWidth(30)
    @ExcelProperty(value = "实退金额(元)")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("实退金额(元)")
    private BigDecimal itemReturnPrice;

    @ColumnWidth(30)
    @ExcelProperty(value = "收货备注")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("收货备注")
    private String returnedRemark;

    @ColumnWidth(30)
    @ExcelProperty(value = "退款备注")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("退款备注")
    private String refundRemark;

    @ColumnWidth(30)
    @ExcelProperty(value = "取消售后备注")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("取消售后备注")
    private String cancelPostsaleRemark;

    @ColumnWidth(30)
    @ExcelProperty(value = "取消原因")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("取消原因")
    private String cancelPostsaleReason;

    @ColumnWidth(30)
    @ExcelProperty(value = "发起人")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("发起人")
    private String handleUserName;

    @ColumnWidth(30)
    @ExcelProperty(value = "医生ID")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ColumnWidth(30)
    @ExcelProperty(value = "医生姓名")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ColumnWidth(30)
    @ExcelProperty(value = "负责bd")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("负责bd")
    private String businessName;

    @ColumnWidth(30)
    @ExcelProperty(value = "办事处")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("办事处")
    private String deptNameRegion1;

    @ColumnWidth(30)
    @ExcelProperty(value = "分公司")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("分公司")
    private String deptNameRegion2;

    @ColumnWidth(30)
    @ExcelProperty(value = "大区")
    @HeadFontStyle(color = Font.COLOR_NORMAL)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("大区")
    private String deptNameRegion3;


}
