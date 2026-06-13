package com.naiterui.ehp.bs.cms.modules.represent.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/4
 * @Description:
 */
@Data
@ApiModel(value = "代办员工添加架构保存")
public class SaveRepresentDeptVO implements Serializable{
    private static final long serialVersionUID = 4165712647865320623L;
    
    @ApiModelProperty(value = "erpId")
    @NotNull(message = "员工erp编号不能为空")
    private String erpId;
    @ApiModelProperty(value = "员工茴茴编号Id")
    @NotNull(message = "员工茴茴编号不能为空")
    private Long representId;
    @ApiModelProperty(value = "所属部门Id")
    @NotNull(message = "员工所属部门不能为空")
    private Long myDepartmentId;
    @ApiModelProperty(value = "管理部门")
    Set<Long> managementDepartmentIdList;
}