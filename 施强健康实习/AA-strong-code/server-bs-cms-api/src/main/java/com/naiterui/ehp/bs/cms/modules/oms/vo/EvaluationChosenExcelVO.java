package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.NumberFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zws
 * 精选或发布评价导出excel
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class EvaluationChosenExcelVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "满意度ID", index = 0)
    private Long id;

    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @NumberFormat(value = "#" )
    @ExcelProperty(value = "问诊单号", index = 1)
    private Long businessId;

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "医生ID", index = 2)
    private Long doctorId;

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "医生姓名", index = 3)
    private String doctorName;

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "用户ID", index = 4)
    private Long ucPatientId;

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "用户姓名", index = 5)
    private String patientName;

    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "互联网医院", index = 6)
    private String agencyName;

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "评价状态", index = 7)
    private String evaluateStatusStr;

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "精选状态", index = 8)
    private String chosenStatusString;

    @ColumnWidth(15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @NumberFormat(value = "#.#")
    @ExcelProperty(value = "星级分数", index = 9)
    private BigDecimal score;

    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "创建时间", index = 10)
    private String createdAt;

    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "评价时间", index = 11)
    private String chosenTime;

    @ColumnWidth(10)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "评价人", index = 12)
    private Long evaluatorId;

    @ColumnWidth(30)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "评价内容", index = 13)
    private String content;

}
