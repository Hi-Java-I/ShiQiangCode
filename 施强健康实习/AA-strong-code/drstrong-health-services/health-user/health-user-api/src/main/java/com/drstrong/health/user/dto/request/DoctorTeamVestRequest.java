package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class DoctorTeamVestRequest {

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    //聊天组别 id
    @ApiModelProperty("聊天组别id")
    private String groupId;

}
