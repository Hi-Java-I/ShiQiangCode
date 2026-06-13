package com.naiterui.ehp.bs.cms.modules.cdr.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2023/6/25
 */
@Data
@ApiModel("通话数据导出VO")
public class CdrExportExcel {

    @ColumnWidth(25)
    @ExcelProperty(value = "erpId")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("erpId")
    private String erpId;

    @ColumnWidth(25)
    @ExcelProperty(value = "姓名")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("姓名")
    private String name;

    @ColumnWidth(25)
    @ExcelProperty(value = "电话外呼数")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("电话外呼数")
    private Integer callOut;

    @ColumnWidth(25)
    @ExcelProperty(value = "成功接通数")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("成功接通数")
    private Integer successConnections;

    @ColumnWidth(25)
    @ExcelProperty(value = "电话沟通的去重数")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("电话沟通的患者去重数")
    private Integer distinctPatientCount;


    @ColumnWidth(25)
    @ExcelProperty(value = "岗位")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("岗位")
    private String jobName;

    @ColumnWidth(25)
    @ExcelProperty(value = "大区")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("大区")
    private String majorAreaName;

    @ColumnWidth(25)
    @ExcelProperty(value = "分公司")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("分公司")
    private String branchOfficeName;

    @ColumnWidth(25)
    @ExcelProperty(value = "宣广部门")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("宣广部门")
    private String dptName;

}
