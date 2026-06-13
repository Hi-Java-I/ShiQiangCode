package com.naiterui.ehp.bs.cms.modules.evaluation.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.doctor.serviceRecord.convert.LocalDateConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @author zhangzhenwu
 * @date 2023/10/19
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DaEvaluationExcel implements Serializable {

    private static final long serialVersionUID = -8541344869362732201L;

    @ColumnWidth(30)
    @ExcelProperty(value = "医生名", index = 0)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("医生名")
    private String doctorName;

    @ColumnWidth(30)
    @ExcelProperty(value = "健管名", index = 1)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("健管名")
    private String daUserName;

    @ColumnWidth(30)
    @ExcelProperty(value = "评价分数", index = 2)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("评价分数")
    private Integer bdEvaluationScore;

    @ColumnWidth(20)
    @ExcelProperty(value = "评价日期", converter = LocalDateConverter.class, index = 3)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("评价日期")
    private LocalDate statisticsDate;

    @ColumnWidth(20)
    @ExcelProperty(value = "评价月份", index = 4)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("评价月份")
    private String evaluationMonth;

}
