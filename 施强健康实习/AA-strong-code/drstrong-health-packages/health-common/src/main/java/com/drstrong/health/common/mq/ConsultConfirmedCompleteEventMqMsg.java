package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 咨询待确认完成事件工单消息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultConfirmedCompleteEventMqMsg extends BaseMessage {

    @ApiModelProperty(value = "医生uc_id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者uc_id")
    private Long ucPatientId;

    @ApiModelProperty(value = "问诊ID")
    private Long consultId;

    @ApiModelProperty(value = "问诊类型：0图文问诊、1音视频问诊、2电话咨询")
    private Integer consultType;

    @Override
    public String getSerialNumber() {
        return String.valueOf(consultId);
    }

}
