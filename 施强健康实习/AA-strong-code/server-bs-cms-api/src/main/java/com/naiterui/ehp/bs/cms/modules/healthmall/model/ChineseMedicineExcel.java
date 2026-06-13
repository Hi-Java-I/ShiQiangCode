package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author liuqiuyi
 * @date 2023/8/2 17:15
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("中药材库导出对象")
@HeadFontStyle
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class ChineseMedicineExcel implements Serializable {
    private static final long serialVersionUID = -2650728626531467507L;

    @ColumnWidth(20)
    @ExcelProperty(value = "中药材编码")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("中药材编码")
    private String medicineCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "药材名称")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("药材名称")
    private String medicineName;

    @ColumnWidth(20)
    @ExcelProperty(value = "药材别名")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("药材别名")
    private String aliNames;

    @ColumnWidth(20)
    @ExcelProperty(value = "剂型")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("剂型")
    private String dosageForm;

    @ColumnWidth(20)
    @ExcelProperty(value = "最大剂量提醒值")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("最大剂量提醒值")
    private BigDecimal maxDosage;


    @ColumnWidth(20)
    @ExcelProperty(value = "相反药材")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER, wrapped = true)
    @ApiModelProperty("相反药材")
    private String conflictMedicineName;
}
