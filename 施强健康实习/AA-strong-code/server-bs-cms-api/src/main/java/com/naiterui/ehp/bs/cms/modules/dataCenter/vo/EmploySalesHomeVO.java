package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @Auther: lw
 * @Date: 2020/5/31
 * @Description:
 */
@Data
@ToString
@ApiModel(value = "筛选员工销售数据首页")
public class EmploySalesHomeVO{
    @ApiModelProperty(value = "中药销售额开始")
    private BigDecimal chineseSalesStart;
    @ApiModelProperty(value = "中药销售额结束")
    private BigDecimal chineseSalesEnd;
    @ApiModelProperty(value = "西药销售额开始")
    private BigDecimal westernSalesStart;
    @ApiModelProperty(value = "西药销售额结束")
    private BigDecimal westernSalesEnd;
    @ApiModelProperty(value = "销售额开始")
    private BigDecimal allSalesStart;
    @ApiModelProperty(value = "销售额结束")
    private BigDecimal allSalesEnd;
    @ApiModelProperty(value = "客户数开始")
    private Long recomDoctorNumStart;
    @ApiModelProperty(value = "客户数结束")
    private Long recomDoctorNumEnd;
    @ApiModelProperty(value = "付款单数开始")
    private Long bugRecomNumStart;
    @ApiModelProperty(value = "付款单数结束")
    private Long bugRecomNumEnd;

    @ApiModelProperty(value = "部门Id")
    private Long deptId;

    /**
     * 是否有筛选条件
     * @return
     */
    public Boolean isFilter(){
        return chineseSalesStart !=null || chineseSalesEnd !=null || westernSalesStart !=null || westernSalesEnd !=null
                || allSalesStart !=null || allSalesEnd !=null || recomDoctorNumStart !=null || recomDoctorNumEnd !=null || bugRecomNumStart !=null  || bugRecomNumEnd !=null;
    }
}