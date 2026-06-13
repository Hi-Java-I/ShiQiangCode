package com.drstrong.health.cure.dto;

import com.drstrong.health.common.enums.ConsultReservationEventTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.cure.entity.ConsultReservationInfo;
import com.drstrong.health.cure.entity.CureConsult;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultReservationMessageRequest {

    @ApiModelProperty("问诊记录")
    private CureConsult consult;

    @ApiModelProperty("问诊记录")
    private ConsultReservationInfo reservationInfo;

    @ApiModelProperty("发送人")
    private String fromUserId;

    @ApiModelProperty("用户类型")
    private UserTypeEnum fromUserType;

    @ApiModelProperty("首次确认")
    private boolean firstConfirm;

    @ApiModelProperty("事件类型")
    private ConsultReservationEventTypeEnum eventTypeEnum;

}
