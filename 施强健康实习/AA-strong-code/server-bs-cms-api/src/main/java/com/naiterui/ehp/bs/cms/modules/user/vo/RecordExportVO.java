package com.naiterui.ehp.bs.cms.modules.user.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/8
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ApiModel(description = "审核工作量导出")
public class RecordExportVO{

    @ColumnWidth(20)
    @ExcelProperty(value = "大区", index = 0)
    @ApiModelProperty(value = "大区")
    private String region;

    @ColumnWidth(10)
    @ExcelProperty(value = "医生ID", index = 1)
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ColumnWidth(20)
    @ExcelProperty(value = "医生姓名", index = 2)
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ColumnWidth(50)
    @ExcelProperty(value = "修改内容", index = 3)
    @ApiModelProperty(value = "修改内容")
    private String auditContent;

    @ColumnWidth(20)
    @ExcelProperty(value = "审核时间", index = 4)
    @ApiModelProperty(value = "审核时间")
    private String createdAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "审核人", index = 5)
    @ApiModelProperty(value = "审核人")
    private String createdBy;

    @ColumnWidth(15)
    @ExcelProperty(value = "审核类型", index = 6)
    @ApiModelProperty(value = "审核类型（ 1：认证 2：备案）")
    private String auditType;
}
