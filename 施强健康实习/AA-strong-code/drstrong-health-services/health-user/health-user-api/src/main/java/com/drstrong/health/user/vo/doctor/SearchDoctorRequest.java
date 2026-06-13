package com.drstrong.health.user.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel
public class SearchDoctorRequest {

    @ApiModelProperty("医生姓名")
    private String name;

    @ApiModelProperty("医院名/机构名称")
    private String hospitalName;

    @ApiModelProperty("医生科室Id")
    private Long departmentId;

    @ApiModelProperty("区域id")
    private Long cityId;

    @ApiModelProperty("职业类型")
    private Integer careerType;

    @ApiModelProperty("每页条数")
    private Integer pageSize;

    @ApiModelProperty("页数")
    private Integer currPage;

}
