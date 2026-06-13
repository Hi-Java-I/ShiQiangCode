package com.drstrong.health.cure.service.eventTrace.factory;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.model.event.content.ConfirmConsultReservationEventContent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName DaConfirmPhoneConsultTraceEvent
 * @Description
 * @Author zhangzhenwu
 * @Date 2025/11/25
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ConfirmConsultTraceEvent implements BaseEvent {

    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty("确认人")
    private Integer confirmRole;

    @ApiModelProperty("确认人ucId")
    private Long confirmUcId;

    @ApiModelProperty("事件内容")
    private ConfirmConsultReservationEventContent content;

    @Override
    public String getCode() {
        return EventTraceConstant.ACTIVITY_PROJECT_WOMEN_OPEN_IM_MSG;
    }

    @Override
    public String getName() {
        return null;
    }
}
