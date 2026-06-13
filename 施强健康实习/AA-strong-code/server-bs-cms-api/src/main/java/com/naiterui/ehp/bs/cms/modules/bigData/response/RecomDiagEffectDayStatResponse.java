package com.naiterui.ehp.bs.cms.modules.bigData.response;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecomDiagEffectDayStatResponse {
    @ApiModelProperty("诊断名称")
    @ExcelProperty("诊断名称")
    @ColumnWidth(20) // 设置列宽为20个字符
    private String diagnosisName;

    @ExcelProperty("诊断类型")
    @ApiModelProperty(hidden = true)
    @ColumnWidth(15)
    private String diagnosisTypeStr;

    @ApiModelProperty("处方开具数")
    @ExcelProperty("处方开具数")
    @ColumnWidth(15) // 设置列宽为15个字符
    private Long recomCnt;

    @ApiModelProperty("处方已购数")
    @ExcelProperty("处方已购数")
    @ColumnWidth(15) // 设置列宽为15个字符
    private Long recomBuyCnt;

    @ApiModelProperty("处方判定数")
    @ExcelProperty("处方判定数")
    @ColumnWidth(15) // 设置列宽为15个字符
    private Long judgeCnt;


    @ApiModelProperty("诊断id")
    @ExcelProperty("诊断id") // 添加ExcelProperty注解并设置列名
    @ColumnWidth(15) // 设置列宽为15个字符
    private Long diagnosisId;

    @ApiModelProperty("推荐处方判定数（无修改)")
    @ExcelProperty("推荐处方判定数（无修改)")
    @ColumnWidth(20) // 设置列宽为20个字符
    private Long prescriptionJudgeCnt;

    @ApiModelProperty("关联药品判定数")
    @ExcelProperty("关联药品判定数")
    @ColumnWidth(20) // 设置列宽为20个字符
    private Long skuJudgeCnt;

    @ApiModelProperty(hidden = true)
    @ExcelProperty("诊断有效率")
    @ColumnWidth(15) // 设置列宽为15个字符
    private String validRateStr;

    @ApiModelProperty(hidden = true)
    @ExcelProperty("诊断治愈率")
    @ColumnWidth(15) // 设置列宽为15个字符
    private String cureRateStr;

    @ApiModelProperty("诊断类型")
    @ExcelIgnore
    private Integer diagnosisType;

    @ApiModelProperty("诊断有效率")
    @ExcelIgnore
    private BigDecimal validRate;

    @ApiModelProperty("诊断治愈率")
    @ExcelIgnore
    private BigDecimal cureRate;

    @ApiModelProperty("治愈处方数")
    @ExcelIgnore
    private Long cureCnt;

    @ApiModelProperty("有效加治愈处方数")
    @ExcelIgnore
    private Long effectiveCnt;

    @ApiModelProperty("判定无效处方数")
    @ExcelIgnore
    private Long invalidCnt;


    public String getValidRateStr() {
        return validRate!=null?validRate.multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toPlainString() + "%":"";
    }

    public String getCureRateStr() {
        return cureRate!=null?cureRate.multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toPlainString() + "%":"";
    }
}
