package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AutoConfirmFollowupDateMsg extends BaseMessage {

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("场景值")
    private String sceneCode;

    @ApiModelProperty("预约单id")
    private Long cureReserveId;

    @ApiModelProperty("群聊id")
    private String groupId;
}
