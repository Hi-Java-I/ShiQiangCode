package com.drstrong.health.common.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "推荐医生信息VO")
public class RecommendDoctorInfoVO {

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "职称")
    private String title;

    @ApiModelProperty(value = "部门")
    private String department;

    @ApiModelProperty(value = "医院")
    private String hospital;

    @ApiModelProperty(value = "擅长")
    private String expertise;

    @ApiModelProperty(value = "用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "头像url")
    private String headUrl;

}
