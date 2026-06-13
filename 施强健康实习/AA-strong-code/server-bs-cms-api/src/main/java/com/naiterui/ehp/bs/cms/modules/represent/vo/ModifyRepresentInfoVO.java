package com.naiterui.ehp.bs.cms.modules.represent.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/4
 * @Description:
 */
@Data
@ApiModel(value = "员工信息编辑保存")
public class ModifyRepresentInfoVO implements Serializable{
    private static final long serialVersionUID = -7999821228385533207L;
    
    @NotBlank(message = "代表ERP编号不能为空")
    @ApiModelProperty(value = "erpId")
    private String erpId;
    @NotNull(message = "代表茴茴编号不能为空")
    @ApiModelProperty(value = "代表Id")
    private Long representId;
    @ApiModelProperty(value = "职位Id")
    private Long userTitleId;
    @ApiModelProperty(value = "所属部门Id")
    private Long myDepartmentId;
    @ApiModelProperty(value = "管理部门")
    Set<Long> managementDepartmentIdList;
}