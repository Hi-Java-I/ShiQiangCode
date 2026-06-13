package com.naiterui.ehp.bs.cms.modules.bigData.response;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecomSkuEffectDayStatResponse {

    @ApiModelProperty("诊断名称")
    @ExcelProperty(value = "诊断名称")
    private String diagnosisName;

    @ApiModelProperty("药品id")
    @ExcelProperty(value = "SKU ID")
    private Long skuId;

    @ApiModelProperty("药品编号")
    @ExcelProperty(value = "SKU 编码")
    private String skuCode;

    @ApiModelProperty("药品名称")
    @ExcelProperty(value = "SKU 名称")
    private String skuName;

    @ApiModelProperty("处方判定数")
    @ExcelProperty(value = "处方判定数")
    private Long judgeCnt;

    @ApiModelProperty(value = "药品有效率",hidden = true)
    @ExcelProperty(value = "药品有效率")
    private String validRateStr;

    @ApiModelProperty(value = "药品治愈率",hidden = true)
    @ExcelProperty(value = "药品治愈率")
    private String cureRateStr;

    @ApiModelProperty("主键id")
    @ExcelIgnore
    private Long id;

    @ApiModelProperty("诊断id")
    @ExcelProperty(value = "诊断id")
    @ExcelIgnore
    private Long diagnosisId;

    @ApiModelProperty("治愈处方数")
    @ExcelProperty(value = "治愈处方数")
    @ExcelIgnore
    private Long cureCnt;

    @ApiModelProperty("有效加治愈处方数")
    @ExcelProperty(value = "有效加治愈处方数")
    @ExcelIgnore
    private Long effectiveCnt;

    @ApiModelProperty("判定无效处方数")
    @ExcelProperty(value = "判定无效处方数")
    @ExcelIgnore
    private Long invalidCnt;

    @ApiModelProperty("有效率")
    @ExcelProperty(value = "有效率")
    @ExcelIgnore
    private BigDecimal validRate;

    @ApiModelProperty("治愈率")
    @ExcelProperty(value = "治愈率")
    @ExcelIgnore
    private BigDecimal cureRate;

    public String getValidRateStr() {
        return validRate!=null?validRate.multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toPlainString() + "%":"";
    }

    public String getCureRateStr() {
        return cureRate!=null?cureRate.multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toPlainString() + "%":"";
    }
}
