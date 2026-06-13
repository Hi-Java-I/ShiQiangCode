package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("待办请求实体类")
public class BacklogRequest implements Serializable {

    @ApiModelProperty("页码")
    private Integer pageNo = 1;

    @ApiModelProperty("页码大小")
    private Integer pageSize = 20;

    @ApiModelProperty("医生户中心id")
    @NotNull(message = "医生用户中心id不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("0医生预约挂号、1续方申请 、2待接诊 ，不传表示全部")
    private Integer businessType;

    @ApiModelProperty("项目类型，1：数字营销项目")
    private Integer projectType;
}
