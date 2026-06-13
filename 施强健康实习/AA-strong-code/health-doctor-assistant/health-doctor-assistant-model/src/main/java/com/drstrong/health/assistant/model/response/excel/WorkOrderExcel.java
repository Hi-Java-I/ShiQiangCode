package com.drstrong.health.assistant.model.response.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.drstrong.health.assistant.model.response.convert.LocalDateTimeConverter;
import com.drstrong.health.assistant.model.response.convert.WorkOrderIsValid2Converter;
import com.drstrong.health.assistant.model.response.schedule.ScheduleThemeVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author zzw
 * @date 2023/02/08
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class WorkOrderExcel implements Serializable {

    @ColumnWidth(20)
    @ExcelProperty(value = "工单id")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("工单id")
    private String workOrderId;

    @ColumnWidth(20)
    @ExcelProperty(value = "提醒人")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("提醒人")
    private String reminder;

    @ColumnWidth(20)
    @ExcelProperty(value = "工单任务")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("工单任务")
    private String workOrderTask;

    @ColumnWidth(30)
    @ExcelProperty(value = "工单类型")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("工单类型")
    private String businessTypeDesc;

    @ColumnWidth(20)
    @ExcelProperty(value = "工单状态")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("工单状态+子状态")
    private String workOrderStatusDesc;

    @ColumnWidth(20)
    @ExcelProperty(value = "转交状态")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER, dataFormat = 2)
    @ApiModelProperty("转交状态")
    private String transferFlagDesc;

    @ColumnWidth(20)
    @ExcelProperty(value = "有效状态",converter = WorkOrderIsValid2Converter.class)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("有效状态")
    private Integer isValid;

    @ColumnWidth(20)
    @ExcelProperty(value = "当前处理人")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("当前处理人")
    private String acceptorName;

    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("创建时间")
    private LocalDateTime createdOn;

    @ColumnWidth(20)
    @ExcelProperty(value = "分配时间", converter = LocalDateTimeConverter.class)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("分配时间")
    private LocalDateTime startTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "处理时间", converter = LocalDateTimeConverter.class)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("处理时间")
    private LocalDateTime dealTime;

    @ColumnWidth(20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ExcelProperty(value = "结束时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("结束时间")
    private LocalDateTime completeTime;
}
