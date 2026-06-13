package com.drstrong.health.user.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("医生VO")
public class PartDoctorVO {

    @ApiModelProperty("医生id")
    private Long id;

    @ApiModelProperty("医生姓名")
    private String name;

    @ApiModelProperty("医生用户中心id")
    private Long ucUserId;

    @ApiModelProperty("职级: 0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private Integer titleId;

    @ApiModelProperty("部门id")
    private Integer departmentId;

    @ApiModelProperty("科室")
    private String departmentName;

    @ApiModelProperty("医院ID，0代表其他")
    private Integer hospitalId;

    @ApiModelProperty("其他医院名称")
    private String hospitalName;

    @ApiModelProperty("医生备案机构ID")
    private Integer agencyId;
}
