package com.drstrong.health.cure.vo.patient;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel
public class CurePatientVO {

    @ApiModelProperty("患者id")
    private Long ucUserId;

    @ApiModelProperty("患者姓名")
    private String name;

    @ApiModelProperty("头像url")
    private String headUrl;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("性别  0：女 1：男  2：未知")
    private Integer gender;

    @ApiModelProperty("就诊医院")
    private String hospital;
}
