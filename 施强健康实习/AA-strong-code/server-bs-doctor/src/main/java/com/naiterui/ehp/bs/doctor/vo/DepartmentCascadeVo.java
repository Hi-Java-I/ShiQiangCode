package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "DepartmentCascadeVo", description = "科室VO")
public class DepartmentCascadeVo implements Serializable {

    private static final long serialVersionUID = 5597114548388509602L;

    @ApiModelProperty(value = "科室id")
    private Integer departId;

    @ApiModelProperty(value = "科室名称")
    private String departName;

    @ApiModelProperty(value = "父级科室ID")
    private int parentId;

    @ApiModelProperty(value = "二级科室信息")
    private List<DepartmentVo> secondDepart = new ArrayList<>();

}


