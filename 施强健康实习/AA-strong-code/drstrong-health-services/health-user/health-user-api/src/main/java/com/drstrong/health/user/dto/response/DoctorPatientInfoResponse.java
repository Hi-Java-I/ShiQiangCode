package com.drstrong.health.user.dto.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class DoctorPatientInfoResponse {

    @ApiModelProperty(value = "医生ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者ucId")
    private Long ucPatientId;

    @ApiModelProperty(value = "群组id")
    private String groupId;

    @ApiModelProperty(value = "群组类型")
    private Integer groupType;
}
