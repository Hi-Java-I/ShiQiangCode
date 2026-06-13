package com.naiterui.ehp.bs.cms.modules.represent.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SearchRepresentInfoVO {

    @ApiModelProperty(value = "erp编号")
    private String erpId;

    @ApiModelProperty(value = "员工Id")
    private Long representId;

    @ApiModelProperty(value = "员工姓名")
    private String representName;

    @ApiModelProperty(value = "员工部门")
    private String deptName;

}
