package com.drstrong.health.user.vo.erp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ErpDepartmentVO {
    @ApiModelProperty("部门ID")
    private Long id;
    @ApiModelProperty("部门代码")
    private String dptCode;
    @ApiModelProperty("部门名称")
    private String dptName;
    @ApiModelProperty("父部门ID")
    private Long parentId;
    @ApiModelProperty("公司ID")
    private Long companyId;
    @ApiModelProperty("公司名称")
    private String companyName;
    @ApiModelProperty("是否分公司")
    private Boolean isBranchcompany;
    @ApiModelProperty("子部门")
    private List<ErpDepartmentVO> child;
}
