package com.naiterui.ehp.bs.cms.modules.baseSales.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author liping
 * @since 2023/2/10
 */
@Data
public class BaseSalesVO {

    @ApiModelProperty(value = "ERP编号")
    private String erpId;

    @ApiModelProperty(value = "员工名")
    private String staffName;

    @ApiModelProperty(value = "部门id")
    private Long deptId;

    @ApiModelProperty(value = "部门编号")
    private String deptCode;

    @ApiModelProperty(value = "最新部门")
    private String deptName;

    @ApiModelProperty(value = "岗位")
    private String jobName;

    @ApiModelProperty(value = "在职状态")
    private String state;

    @ApiModelProperty(value = "基础销售额")
    private BigDecimal baseSales;

    @ApiModelProperty(value = "修改时间")
    private String changeDate;

}
