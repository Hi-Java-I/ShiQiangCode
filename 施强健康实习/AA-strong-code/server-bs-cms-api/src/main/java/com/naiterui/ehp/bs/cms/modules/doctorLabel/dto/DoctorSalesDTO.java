package com.naiterui.ehp.bs.cms.modules.doctorLabel.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/2/14
 */
@Data
public class DoctorSalesDTO {

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "海南新特药Ⅰ型销售额")
    private BigDecimal hXtISales;

    @ApiModelProperty(value = "桐庐新特药Ⅰ型销售额")
    private BigDecimal tXtISales;

    @ApiModelProperty(value = "海南新特药Ⅱ型销售额")
    private BigDecimal hXtIiSales;

    @ApiModelProperty(value = "桐庐新特药Ⅱ型销售额")
    private BigDecimal tXtIiSales;

    @ApiModelProperty(value = "海南中药销售额")
    private BigDecimal hChineseSales;

    @ApiModelProperty(value = "桐庐中药销售额")
    private BigDecimal tChineseSales;

    @ApiModelProperty(value = "主推健康用品销售额")
    private BigDecimal mainHlSales;

    @ApiModelProperty(value = "常规健康用品销售额")
    private BigDecimal routineHlSales;

    @ApiModelProperty(value = "海南常用药销售额")
    private BigDecimal hUsSales;

    @ApiModelProperty(value = "桐庐常用药销售额")
    private BigDecimal tUsSales;

    @ApiModelProperty(value = "总销售额")
    private BigDecimal totalSales;

    @ApiModelProperty(value = "标签类型")
    private Integer type;
}
