package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.*;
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
public class CmsOrderInvoiceBaseInfoExcel {


//	@ColumnWidth(25)
//	@ExcelProperty(value = "发票id")
//	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
//	@ApiModelProperty("发票id")
//	private Long invoiceId;


	@ColumnWidth(35)
	@ExcelProperty(value = "发票编号")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("发票编号")
	private String invoiceSn;


	@ColumnWidth(25)
	@ExcelProperty(value = "订单号")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("订单编号")
	private String orderSn;

	@ColumnWidth(25)
	@ExcelProperty(value = "订单类型")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("订单类型")
	private String orderTypeStr;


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


	@ColumnWidth(20)
	@ExcelProperty(value = "订单创建时间", converter = LocalDateTimeConverter.class)
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("订单创建时间")
	private LocalDateTime orderCreateTime;



	@ColumnWidth(15)
	@ExcelProperty(value = "发票类型", converter = InvoiceTypeConverter.class)
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("发票类型")
	private Integer invoiceType;



	@ColumnWidth(15)
	@ExcelProperty(value = "发票状态", converter = InvoiceStatusConverter.class)
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("发票状态")
	private Integer invoiceStatus;


	@ColumnWidth(15)
	@ExcelProperty(value = "发票总金额")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER, dataFormat = 2)
	@ApiModelProperty("发票总金额")
	private BigDecimal invoiceAmount;



	@ColumnWidth(20)
	@ExcelProperty(value = "开票申请时间", converter = LocalDateTimeConverter.class)
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("开票申请时间")
	private LocalDateTime invoiceApplyTime;


	@ColumnWidth(15)
	@ExcelProperty(value = "sku 编码")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("sku 编码")
	private String skuCode;


	@ColumnWidth(15)
	@ExcelProperty(value = "供应商编码")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("供应商编码")
	private String supplierCode;



	@ColumnWidth(50)
	@ExcelProperty(value = "sku 名称")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("sku 名称")
	private String skuName;



	@ColumnWidth(15)
	@ExcelProperty(value = "数量")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("数量")
	private  BigDecimal quantity;


	@ColumnWidth(15)
	@ExcelProperty(value = "实付金额")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("实付金额")
	private BigDecimal payTotalAmount;

}
