package com.naiterui.ehp.bs.cms.modules.evaluation.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhangzhenwu
 * @date 2023/10/19
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SynthesisedEvaluationExcel implements Serializable {

    private static final long serialVersionUID = 798525172756548853L;

    @ColumnWidth(30)
    @ExcelProperty(value = "医生名", index = 0)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("医生名")
    private String doctorName;

    @ColumnWidth(30)
    @ExcelProperty(value = "患者评价分数", index = 1)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("患者评价分数")
    private Integer patientEvaluationScore;

    @ColumnWidth(30)
    @ExcelProperty(value = "BD评价分数", index = 2)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("BD评价分数")
    private Integer bdEvaluationScore;

    @ColumnWidth(30)
    @ExcelProperty(value = "健管评价分数", index = 3)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("健管评价分数")
    private Integer daEvaluationScore;

    @ColumnWidth(20)
    @ExcelProperty(value = "平台附加分", index = 4)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("平台附加分")
    private Integer platformEvaluationScore;

    @ColumnWidth(20)
    @ExcelProperty(value = "综合评价分", index = 5)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("综合评价分")
    private BigDecimal synthesisedEvaluationScore;

    @ColumnWidth(20)
    @ExcelProperty(value = "月份", index = 6)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("月份")
    private String evaluationMonth;

}
