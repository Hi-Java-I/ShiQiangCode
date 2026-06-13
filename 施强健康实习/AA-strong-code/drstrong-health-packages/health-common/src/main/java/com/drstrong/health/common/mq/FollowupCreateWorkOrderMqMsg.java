package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FollowupCreateWorkOrderMqMsg extends BaseMessage {

    @ApiModelProperty("患者UC用户ID")
    private Long ucPatientId;

    @ApiModelProperty("医生UC用户ID")
    private Long ucDoctorId;
}
