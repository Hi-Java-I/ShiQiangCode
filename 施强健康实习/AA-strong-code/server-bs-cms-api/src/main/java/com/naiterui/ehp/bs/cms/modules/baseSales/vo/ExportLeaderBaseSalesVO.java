package com.naiterui.ehp.bs.cms.modules.baseSales.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author liping
 * @since 2023/2/16
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ApiModel(description = "部门负责人基础销售额导出信息")
public class ExportLeaderBaseSalesVO implements Serializable {

    @ColumnWidth(20)
    @ExcelProperty(value = "员工ERP编号", index = 0)
    @ApiModelProperty("员工ERP编号")
    private String erpId;

    @ColumnWidth(20)
    @ExcelProperty(value = "员工名", index = 1)
    @ApiModelProperty(value = "员工名")
    private String staffName;

    @ColumnWidth(20)
    @ExcelProperty(value = "最新部门", index = 2)
    @ApiModelProperty(value = "部门编号")
    private String deptCode;

    @ColumnWidth(30)
    @ExcelProperty(value = "部门最新名称", index = 3)
    @ApiModelProperty(value = "部门最新名称")
    private String deptName;

    @ColumnWidth(20)
    @ExcelProperty(value = "岗位", index = 4)
    @ApiModelProperty(value = "岗位")
    private String jobName;

    @ColumnWidth(20)
    @ExcelProperty(value = "基础销售额", index = 5)
    @ApiModelProperty(value = "基础销售额")
    private BigDecimal baseSales;

    @ColumnWidth(30)
    @ExcelProperty(value = "修改时间", index = 6)
    @ApiModelProperty(value = "修改时间")
    private String changeDate;

}
