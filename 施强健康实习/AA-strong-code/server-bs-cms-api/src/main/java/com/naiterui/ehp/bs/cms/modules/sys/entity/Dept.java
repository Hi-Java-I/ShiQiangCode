package com.naiterui.ehp.bs.cms.modules.sys.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 部门管理
 */
@EqualsAndHashCode(callSuper = false)
@TableName("dept")
@ApiModel(value = "部门管理")
public class Dept extends BaseTree implements Serializable {

    private static final long serialVersionUID = 3356502919843048284L;

    @ApiModelProperty(value = "部门名称")
    private String name;

    @ApiModelProperty(value = "上级部门名称",hidden = true)
    @TableField(exist = false)
    private String parentName;

    @ApiModelProperty(value = "排序",hidden = true)
    private Integer orderNum;

    @ApiModelProperty(value = "是否删除",hidden = true)
    @TableLogic
    private Integer delFlag;

    @ApiModelProperty(value = "是否是其管辖部门")
    @TableField(exist = false)
    private Boolean isManagementDepartment = false;
    @ApiModelProperty(value = "是否是其直接管辖部门")
    @TableField(exist = false)
    private Integer deptDirectlyUnderStatus = 0;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public Integer getOrderNum() {
        return orderNum;
    }

    public void setOrderNum(Integer orderNum) {
        this.orderNum = orderNum;
    }

    public Integer getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(Integer delFlag) {
        this.delFlag = delFlag;
    }

    public Boolean getManagementDepartment() {
        return isManagementDepartment;
    }

    public void setManagementDepartment(Boolean managementDepartment) {
        isManagementDepartment = managementDepartment;
    }

    public Integer getDeptDirectlyUnderStatus() {
        return deptDirectlyUnderStatus;
    }

    public void setDeptDirectlyUnderStatus(Integer deptDirectlyUnderStatus) {
        this.deptDirectlyUnderStatus = deptDirectlyUnderStatus;
    }
}
