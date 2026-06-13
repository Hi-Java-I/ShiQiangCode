package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 咨询预约mq
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ConsultReservationInfoMqMsg extends BaseMessage {

    @ApiModelProperty(value = "医生uc_id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者uc_id")
    private Long ucPatientId;

    @ApiModelProperty(value = "问诊ID")
    private Long consultId;

    @ApiModelProperty(value = "问诊类型：0图文问诊、1音视频问诊、2电话咨询")
    private Integer consultType;

    @ApiModelProperty(value = "确认记录ID")
    private Long confirmRecordId;

    @ApiModelProperty(value = "咨询预约ID")
    private Long consultReservationInfoId;

    /**
     * 咨询预约事件类型
     *
     * @see com.drstrong.health.common.enums.ConsultReservationEventTypeEnum
     */
    private Integer consultReservationEventType;

    @Override
    public String getSerialNumber() {
        return String.valueOf(consultId);
    }

}
