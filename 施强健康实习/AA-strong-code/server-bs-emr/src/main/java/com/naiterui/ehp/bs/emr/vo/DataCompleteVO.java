package com.naiterui.ehp.bs.emr.vo;


import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ApiModel(value = "数据中心列表-数据完善度", description = "")
public class DataCompleteVO {


    @ColumnWidth(20)
    @ExcelProperty(value = "患者ID")
    @ApiModelProperty("uc患者ID")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    private Long ucPatientId;

    @ExcelIgnore
    @ApiModelProperty("患者ID")
    private Long patientId;

    @ColumnWidth(20)
    @ExcelProperty(value = "患者姓名")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("操作类型 列表")
    @ExcelIgnore
    private Set<Integer> operationTypeList;

    @ColumnWidth(40)
    @ExcelProperty(value = "完善类型")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("操作类型 列表")
    private String operationTypeListStr;

    @ColumnWidth(20)
    @ExcelProperty(value = "完善数量")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("完善数量总和")
    private Long sumRealNum;


}
