package com.naiterui.ehp.bs.cms.modules.cdr.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.InvoiceStatusConverter;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.InvoiceTypeConverter;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.LocalDateTimeConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 通话记录信息导出对象
 *
 * @author zkp
 * @date 2023/0202 17:28
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class CmsCdrInfoExcel {


	@ColumnWidth(25)
	@ExcelProperty(value = "员工ERP编号")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("员工ERP编号")
	private String callerErpId;


	@ColumnWidth(30)
	@ExcelProperty(value = "员工姓名")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("员工姓名")
	private String callerName;

	@ColumnWidth(12)
	@ExcelProperty(value = "患者姓名")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("患者姓名")
	private String calleeName;


	@ColumnWidth(20)
	@ExcelProperty(value = "开始时间")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("开始时间")
	private Date startTime;


	@ColumnWidth(20)
	@ExcelProperty(value = "通话时长")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("通话时长")
	private String durationDesc;


	@ColumnWidth(20)
	@ExcelProperty(value = "结束时间")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("结束时间")
	private Date endTime;


	@ColumnWidth(20)
	@ExcelProperty(value = "录音文件")
	@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
	@ApiModelProperty("录音文件")
	private String audioUrl;




}
