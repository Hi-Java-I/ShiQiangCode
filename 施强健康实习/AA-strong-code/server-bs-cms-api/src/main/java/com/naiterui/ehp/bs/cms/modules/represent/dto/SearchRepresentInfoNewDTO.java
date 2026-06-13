package com.naiterui.ehp.bs.cms.modules.represent.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SearchRepresentInfoNewDTO {

    @ApiModelProperty(value = "员工Id")
    private Long representId;

    @ApiModelProperty(value = "员工姓名")
    private String representName;

    @ApiModelProperty(value = "员工部门")
    private String deptName;

}
