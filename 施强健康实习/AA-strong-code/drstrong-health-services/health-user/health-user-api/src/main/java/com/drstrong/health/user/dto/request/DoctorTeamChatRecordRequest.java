package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DoctorTeamChatRecordRequest {

    @ApiModelProperty(value = "医生团队患者池ID")
    private Long doctorTeamPatientInfoId;

    @ApiModelProperty("项目ID")
//    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @ApiModelProperty("医生团队ID")
//    @NotNull(message = "医生团队ID不能为空")
    private Long doctorTeamId;

    @ApiModelProperty("医生ucId")
//    @NotNull(message = "医生ucId不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucId")
//    @NotNull(message = "患者ucId不能为空")
    private Long ucPatientId;

}
