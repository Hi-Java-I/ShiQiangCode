package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

@ApiModel(value = "DepartmentVo", description = "科室VO")
public class DepartmentVo implements Serializable{
    
    private static final long serialVersionUID = 5597114548388509602L;

    @ApiModelProperty(value = "科室id")
    private Integer departId;

    @ApiModelProperty(value = "科室名称")
    private String departName;

    @ApiModelProperty(value = "父级科室id")
    private int parentId;

    public Integer getDepartId() {
        return departId;
    }
    public void setDepartId(Integer departId) {
        this.departId = departId;
    }
    public String getDepartName() {
        return departName;
    }
    public void setDepartName(String departName) {
        this.departName = departName;
    }
    public int getParentId() {
        return parentId;
    }
    public void setParentId(int parentId) {
        this.parentId = parentId;
    }
}


