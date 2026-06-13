package com.drstrong.health.user.dto.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/3/19 17:44
 */
@Data
public class DoctorStudioVO implements Serializable {

    private Long doctorUserId;
    private String photo;
    private String name;
    private String title;
    private String department;
    private String hospital;

    @ApiModelProperty("0-显示第一执业点 1-显示所属互联网医院  2-均不展示")
    private Integer hospitalDisplayType;

    @ApiModelProperty("医生所属互联网医院")
    private String agencyName;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("互联网医院ID")
    private Integer agencyId;

}
