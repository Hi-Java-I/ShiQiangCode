package com.drstrong.health.assistant.model.response.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.drstrong.health.assistant.model.response.convert.WorkOrderIsValid2Converter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zzw
 * @date 2023/02/17
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class SatisfactionEvaluationExcel implements Serializable {

    @ColumnWidth(20)
    @ExcelProperty(value = "满意度ID")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("满意度ID")
    private Long id;

    @ColumnWidth(20)
    @ExcelProperty(value = "有效工单ID")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("工单ID")
    private String workOrderIds;

    @ColumnWidth(20)
    @ExcelProperty(value = "健管姓名")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("健管姓名")
    private String assistantNames;

    @ColumnWidth(30)
    @ExcelProperty(value = "患者ID")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("患者ID")
    private Long ucPatientId;

    @ColumnWidth(20)
    @ExcelProperty(value = "患者姓名")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("患者姓名+子状态")
    private String patientName;

    @ColumnWidth(20)
    @ExcelProperty(value = "评价状态")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("评价状态")
    private String evaluateStatus;

    @ColumnWidth(20)
    @ExcelProperty(value = "评价结果")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("评价结果")
    private String evaluateResult;

    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("创建时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("评价时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "评价时间")
    private Date evaluateTime;
}
