package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DoctorTeamChatRecordResponse {

    @ApiModelProperty("项目ID")
    private Long projectId;

    @ApiModelProperty("医生团队ID")
    private Long doctorTeamId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("群组ID")
    private String groupId;

    @ApiModelProperty(value = "开始时间")
    private Long startTime;

    @ApiModelProperty(value = "结束时间")
    private Long endTime;
}
