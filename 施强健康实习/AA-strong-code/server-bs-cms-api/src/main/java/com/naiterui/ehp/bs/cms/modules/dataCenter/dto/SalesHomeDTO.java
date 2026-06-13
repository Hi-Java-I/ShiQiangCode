package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/11/5
 * @Description:
 */
@Data
@ApiModel(value = "员工销售数据首页DTO")
public class SalesHomeDTO {
    
    @ExcelIgnore
    @ApiModelProperty(value = "部门Id")
    private Long id;
    
    @ExcelIgnore
    @ApiModelProperty(value = "父级Id")
    private Long parentId;
    
    @ColumnWidth(35)
    @ExcelProperty(value = "区域", index = 0)
    @ApiModelProperty(value = "部门名称(区域)")
    private String name;

    @ColumnWidth(23)
    @ExcelProperty(value = "中药销售额（元）", index = 1)
    @ApiModelProperty(value = "中药销售额")
    private BigDecimal chineseSales = new BigDecimal("0.00");

    @ColumnWidth(23)
    @ExcelProperty(value = "新特药销售额（元）", index = 2)
    @ApiModelProperty(value = "新特药销售额")
    private BigDecimal westernSales = new BigDecimal("0.00");

    @ColumnWidth(23)
    @ExcelProperty(value = "总销售额（元）", index = 3)
    @ApiModelProperty(value = "总销售额")
    private BigDecimal allSales = new BigDecimal("0.00");

    @ExcelProperty(value = "客户数", index = 4)
    @ApiModelProperty(value = "客户数")
    private Long recomDoctorNum = 0L;

    @ColumnWidth(20)
    @ExcelProperty(value = "付款单数", index = 5)
    @ApiModelProperty(value = "付款单数")
    private Long bugRecomNum = 0L;

    @ExcelIgnore
    @ApiModelProperty(value = "部门下是否有代表")
    private Boolean hasRepresent = false;
    
    @ExcelIgnore
    @ApiModelProperty(value = "下级")
    private List<SalesHomeDTO> children = Lists.newArrayList();

    public SalesHomeDTO() {
    }

    public SalesHomeDTO(Long id, Long parentId, String name, BigDecimal chineseSales, BigDecimal westernSales, BigDecimal allSales, Long recomDoctorNum, Long bugRecomNum, Boolean hasRepresent) {
        this.id = id;
        this.parentId = parentId;
        this.name = name;
        this.chineseSales = chineseSales;
        this.westernSales = westernSales;
        this.allSales = allSales;
        this.recomDoctorNum = recomDoctorNum;
        this.bugRecomNum = bugRecomNum;
        this.hasRepresent = hasRepresent;
    }
}