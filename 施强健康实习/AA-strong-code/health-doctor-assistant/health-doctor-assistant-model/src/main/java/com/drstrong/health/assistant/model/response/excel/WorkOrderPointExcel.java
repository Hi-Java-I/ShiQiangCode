package com.drstrong.health.assistant.model.response.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class WorkOrderPointExcel {

    @ColumnWidth(20)
    @ExcelProperty(value = "工单ID")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("工单ID")
    private String workOrderId;

    @ColumnWidth(30)
    @ExcelProperty(value = "工单类型")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("工单类型")
    private String businessTypeDesc;

    @ColumnWidth(20)
    @ExcelProperty(value = "工单任务")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("工单任务")
    private String workOrderTask;

    @ColumnWidth(20)
    @ExcelProperty(value = "提醒人")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("提醒人")
    private String reminder;

    @ColumnWidth(20)
    @ExcelProperty(value = "积分")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("积分")
    private Integer pointsNum;

}
