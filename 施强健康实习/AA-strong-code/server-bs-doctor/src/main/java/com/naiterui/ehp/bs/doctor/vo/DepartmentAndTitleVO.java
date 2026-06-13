package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "DepartmentAndTitleVO", description = "科室和医生职称")
public class DepartmentAndTitleVO {

    @ApiModelProperty(value = "职称ID")
    private List<DepartmentCascadeVo> departmentList;

    @ApiModelProperty(value = "职称ID")
    private List<DoctorTitleVO> titleList;

}
