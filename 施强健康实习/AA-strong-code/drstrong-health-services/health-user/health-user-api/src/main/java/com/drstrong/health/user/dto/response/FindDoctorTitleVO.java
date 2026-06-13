package com.drstrong.health.user.dto.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/5/16 13:53
 */
@Data
public class FindDoctorTitleVO implements Serializable {

    @ApiModelProperty(value = "医生团队头像")
    private String doctorTeamPhoto;

    @ApiModelProperty("团长姓名")
    private String name;

    @ApiModelProperty(value = "横幅是否显示 false不显示")
    private boolean titleIsShow;

    @ApiModelProperty(value = "找医生是否显示 false不显示")
    private boolean findDoctorIsShow;

    @ApiModelProperty(value = "项目code")
    private String projectCode;

}
