package com.naiterui.ehp.bs.cms.modules.represent.dto;

import com.naiterui.ehp.bs.cms.modules.represent.vo.UserTitle;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/11/4
 * @Description:
 */
@Data
@ApiModel(value = "所属部门和管理部门信息")
public class MyAndManagementDepartmentDTO {
    @ApiModelProperty(value = "所属部门")
    private String myBelongDeptName;
    @ApiModelProperty(value = "是否可以添加管辖部门,0不可以，1可以")
    private Integer managementFlag = 1;
    @ApiModelProperty(value = "所有部门,包含了是否是所属部门字段，供前端渲染使用")
    List<Dept> allDepartmentList = new ArrayList<>(0);
    @ApiModelProperty(value = "所有职位")
    List<UserTitle> allTitle = new ArrayList<>(0);
    @ApiModelProperty(value = "管辖部门")
    List<Dept> managementDepartmentList = new ArrayList<>(0);
}