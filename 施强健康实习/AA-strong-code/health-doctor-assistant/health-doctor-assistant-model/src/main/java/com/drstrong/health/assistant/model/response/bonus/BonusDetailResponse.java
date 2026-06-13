package com.drstrong.health.assistant.model.response.bonus;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("健管提成统计——查看已购明细")
public class BonusDetailResponse {

    @ExcelProperty(value = "工单ID")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("工单Id")
    private String workOrderId;

    @ApiModelProperty("工单业务类型")
    @ExcelIgnore
    private Integer businessType;


    @ApiModelProperty("处方ID")
    @ExcelIgnore
    private Long recomId;

    @ApiModelProperty("处方编号")
    @ExcelProperty(value = "处方ID")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    private String serialNumber;

    @ExcelIgnore
    @ApiModelProperty("医生id")
    private Long doctorId;

    @ExcelIgnore
    @ApiModelProperty("uc医生id")
    private Long ucDoctorId;

    @ExcelProperty(value = "医生姓名")

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ExcelIgnore
    @ApiModelProperty("患者id")
    private Long patientId;

    @ExcelIgnore
    @ApiModelProperty("uc患者id")
    private Long ucPatientId;

    @ExcelProperty(value = "患者姓名")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("患者姓名")
    private String patientName;

    @ExcelProperty(value = "计提销售额（元）")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("计提销售额（元）")
    private BigDecimal jtSales;

    @ExcelProperty(value = "提成金额（元）")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("当期提成金额（元）")
    private BigDecimal jtBonus;

    @ApiModelProperty("群聊id")
    @ExcelIgnore
    private String doctorPatientGroupId;
    @ApiModelProperty("私聊群id")
    @ExcelIgnore
    private String assistantPatientGroupId;
    @ApiModelProperty("导诊群id")
    @ExcelIgnore
    private String guideConsultGroupId;
}
