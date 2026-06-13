package com.drstrong.health.assistant.model.response;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

@ApiModel("医生助手端-数据中心-响应")
@Data
public class DataAnalyseResponse {

    @ExcelIgnore
    @ApiModelProperty("用户中心的用户id")
    private Long ucUserId;

    @ColumnWidth(20)
    @ExcelProperty(value = "ERP编号")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("ERP ID")
    private String erpId;

    @ColumnWidth(20)
    @ExcelProperty(value = "姓名")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("真实姓名")
    private String realName;

    @ColumnWidth(20)
    @ExcelProperty(value = "当期坐班总时长（时)")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("工作时长(秒)")
    private Long totalWorkingSeconds;

    @ColumnWidth(20)
    @ExcelProperty(value = "当期完成工单数")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("完成工单数")
    private Long totalCompleteWorkNum;

    @ColumnWidth(20)
    @ExcelProperty(value = "当期有效工单数")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("累计有效工单数量")
    private Long totalEffectiveWorkNum;

    @ColumnWidth(20)
    @ExcelProperty(value = "当期累计积分数")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("累计积分数量")
    private Long totalPointsNum;

    @ColumnWidth(20)
    @ExcelProperty(value = "当期完善信息数")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("完善信息数量")
    private Long totalCompleteDataNum;

    @ColumnWidth(20)
    @ExcelProperty(value = "当期满意度评价数")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("当期满意度评价数")
    private Long satisfactionEvaluation;
}
