package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.InvoiceConverter;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.LocalDateTimeConverter;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.OrderSubStatusConverter;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.PayChannelConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单信息导出对象
 *
 * @author liuqiuyi
 * @date 2021/12/31 17:28
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class CmsOrderBaseInfoExcel {
	@ColumnWidth(25)
	@ExcelProperty(value = "订单号")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("订单编号")
	private String orderSn;

	@ColumnWidth(12)
	@ExcelProperty(value = "处方ID")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("处方ID")
	private String businessId;

	@ColumnWidth(12)
	@ExcelProperty(value = "用户ID")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("用户id")
	private Long userId;

	@ColumnWidth(15)
	@ExcelProperty(value = "收货人")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("收货人姓名")
	private String receiverName;

	@ColumnWidth(30)
	@ExcelProperty(value = "店铺")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("店铺")
	private String storeName;

	@ColumnWidth(12)
	@ExcelProperty(value = "供应商")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("供应商")
	private String supplierName;

	@ColumnWidth(12)
	@ExcelProperty(value = "商品总价")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER, dataFormat = 2)
	@ApiModelProperty("商品总价")
	private BigDecimal totalAmount;

	@ColumnWidth(12)
	@ExcelProperty(value = "配送费")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER, dataFormat = 2)
	@ApiModelProperty("配送费")
	private BigDecimal deliveryAmount;

	@ColumnWidth(12)
	@ExcelProperty(value = "实付")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER, dataFormat = 2)
	@ApiModelProperty("实付")
	private BigDecimal payTotalAmount;

	@ColumnWidth(30)
	@ExcelProperty(value = "流水号")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("支付流水号")
	private String payTransactionId;

	@ColumnWidth(15)
	@ExcelProperty(value = "收款渠道", converter = PayChannelConverter.class)
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("收款渠道")
	private Integer payChannel;

	@ColumnWidth(35)
	@ExcelProperty(value = "订单状态", converter = OrderSubStatusConverter.class)
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("订单状态(子订单)")
	private Integer orderSubStatus;

	@ColumnWidth(20)
	@ExcelProperty(value = "发票状态", converter = InvoiceConverter.class)
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("发票状态")
	private Integer invoiceStatus;

	@ColumnWidth(20)
	@ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("订单创建时间")
	private LocalDateTime orderCreateTime;

	@ColumnWidth(20)
	@ExcelProperty(value = "支付时间", converter = LocalDateTimeConverter.class)
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("支付时间")
	private LocalDateTime paymentTime;

	@ColumnWidth(20)
	@ExcelProperty(value = "发货时间", converter = LocalDateTimeConverter.class)
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("发货时间")
	private LocalDateTime deliveryTime;

	@ColumnWidth(15)
	@ExcelProperty(value = "退款总额")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER, dataFormat = 2)
	@ApiModelProperty("实退金额（元）")
	private BigDecimal returnPrice;

	@ColumnWidth(20)
	@ExcelProperty(value = "退款时间", converter = LocalDateTimeConverter.class)
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("退款时间")
	private LocalDateTime refundAt;
}
