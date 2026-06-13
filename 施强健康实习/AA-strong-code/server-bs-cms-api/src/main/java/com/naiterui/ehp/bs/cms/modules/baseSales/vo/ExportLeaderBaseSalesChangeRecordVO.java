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

/**
 * @author liping
 * @since 2023/2/17
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ApiModel(description = "个人基础销售额变更记录导出信息")
public class ExportLeaderBaseSalesChangeRecordVO implements Serializable {

    @ColumnWidth(30)
    @ExcelProperty(value = "变更时间", index = 0)
    @ApiModelProperty("变更时间")
    private String changeDate;

    @ColumnWidth(50)
    @ExcelProperty(value = "变更详情", index = 1)
    @ApiModelProperty(value = "变更详情")
    private String changeDetail;

    @ColumnWidth(30)
    @ExcelProperty(value = "变更原因", index = 2)
    @ApiModelProperty(value = "变更原因")
    private String changeCause;

    @ColumnWidth(30)
    @ExcelProperty(value = "变更类型", index = 3)
    @ApiModelProperty(value = "变更类型")
    private String changeType;

    @ColumnWidth(30)
    @ExcelProperty(value = "变更操作人", index = 4)
    @ApiModelProperty(value = "变更操作人")
    private String changeOperator;

}
