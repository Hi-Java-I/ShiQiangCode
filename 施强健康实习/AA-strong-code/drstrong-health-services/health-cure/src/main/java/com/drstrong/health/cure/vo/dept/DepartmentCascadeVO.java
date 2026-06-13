package com.drstrong.health.cure.vo.dept;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zkp
 */
@ApiModel(value = "DepartmentCascadeVo", description = "科室VO")
@Data
public class DepartmentCascadeVO implements Serializable{
    

    @ApiModelProperty(value = "科室id")
    private Integer departId;

    @ApiModelProperty(value = "科室名称")
    private String departName;

    @ApiModelProperty(value = "父级科室ID")
    private int parentId;

    @ApiModelProperty(value = "二级科室信息")
    private List<DepartmentVO> secondDepart = new ArrayList<>();

}


