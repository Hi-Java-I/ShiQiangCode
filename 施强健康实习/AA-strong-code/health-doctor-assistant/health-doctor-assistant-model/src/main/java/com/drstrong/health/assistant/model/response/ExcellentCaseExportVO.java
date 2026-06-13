package com.drstrong.health.assistant.model.response;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;

@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ApiModel(description = "优秀案例信息导出")
public class ExcellentCaseExportVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty("健管名")
    @ExcelProperty(value = "健管名", index = 0)
    private String daName;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "工单id")
    @ExcelProperty("工单id")
    private Long workOrderId;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "工单类型")
    @ExcelProperty("工单类型")
    private String workOrderTypeName;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "患者名")
    @ExcelProperty("患者名")
    private String patientName;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "医生名")
    @ExcelProperty("医生名")
    private String doctorName;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "医生对应BD名")
    @ExcelProperty("医生对应BD名")
    private String bdName;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "宣广处")
    @ExcelProperty("宣广处")
    private String dptName;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "分公司")
    @ExcelProperty("分公司")
    private String branchCompanyName;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "大区")
    @ExcelProperty("大区")
    private String majorAreaName;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "背景")
    @ExcelProperty("背景")
    private String caseBackground;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "内容")
    @ExcelProperty("内容")
    private String caseContent;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "结果")
    @ExcelProperty("结果")
    private String caseResult;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.LEFT)
    @ApiModelProperty(value = "价值")
    @ExcelProperty("价值")
    private String caseValue;

}
