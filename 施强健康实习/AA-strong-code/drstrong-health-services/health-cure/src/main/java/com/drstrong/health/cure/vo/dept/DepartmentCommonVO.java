package com.drstrong.health.cure.vo.dept;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;


/**
 * @author wuheng
 * 科室返参
 */
@ApiModel(value = "DepartmentCommonVO", description = "科室")
@Data
@AllArgsConstructor
public class DepartmentCommonVO implements Serializable {


    private static final long serialVersionUID = 263994021621716090L;
    @ApiModelProperty(value = "科室id")
    private Integer id;

    @ApiModelProperty(value = "科室名称")
    private String name;

}


