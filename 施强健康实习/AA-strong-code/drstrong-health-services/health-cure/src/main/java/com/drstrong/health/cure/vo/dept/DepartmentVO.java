package com.drstrong.health.cure.vo.dept;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author zkp
 */
@ApiModel(value = "DepartmentVo", description = "科室VO")
@Data
public class DepartmentVO implements Serializable{
    

    @ApiModelProperty(value = "科室id")
    private Integer departId;

    @ApiModelProperty(value = "科室名称")
    private String departName;

    @ApiModelProperty(value = "父级科室id")
    private int parentId;

}


