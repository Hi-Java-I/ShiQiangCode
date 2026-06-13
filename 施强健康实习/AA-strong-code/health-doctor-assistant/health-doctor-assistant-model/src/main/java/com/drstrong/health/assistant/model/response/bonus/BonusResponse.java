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
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("健管提成统计")
public class BonusResponse {

    @ExcelIgnore
    @ApiModelProperty("自增主键")
    private Long id;

    @ExcelProperty(value = "ERP编号")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("erp编号")
    private String erpId;


    @ExcelProperty(value = "姓名")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("健管姓名")
    private String manageName;

    @ExcelProperty(value = "当期待购工单完成数")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("当期待购工单完成数")
    private Long pendingWorkOrderCnt;

    @ExcelProperty(value = "当期待购工单已购数")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("当期待购工单已购数")
    private Long pendingWorkOrderBuyCnt;

    @ExcelIgnore
    @ApiModelProperty("当期待购工单转化率")
    private BigDecimal pendingWorkOrderBuyRate;


    @ExcelProperty(value = "当期待购工单转化率")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("当期待购工单转化率")
    private String pendingWorkOrderBuyRateStr;

    @ExcelProperty(value = "当期计提销售额（元）")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("当期计提销售额（元）")
    private BigDecimal jtSales;

    @ExcelProperty(value = "历史月退款金额（元）")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("历史月退款金额（元）")
    private BigDecimal refundSales;

    @ExcelProperty(value = "当期提成金额（元）")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ColumnWidth(30)
    @ApiModelProperty("当期提成金额（元）")
    private BigDecimal jtBonus;

    @ExcelIgnore
    @ApiModelProperty("时间类型（1-日 2-周 3-月）")
    private Boolean statType;

    @ExcelIgnore
    @ApiModelProperty("统计时间")
    private LocalDate statDate;


}
