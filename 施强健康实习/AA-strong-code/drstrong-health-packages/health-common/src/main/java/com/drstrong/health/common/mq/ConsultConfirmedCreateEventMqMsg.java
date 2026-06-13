package com.drstrong.health.common.mq;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 咨询待确认创建事件工单消息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultConfirmedCreateEventMqMsg extends BaseMessage {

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

    @ApiModelProperty(value = "期望开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expectedStartTime;

    @ApiModelProperty(value = "期望结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expectedEndTime;

    @ApiModelProperty("就诊人姓名")
    private String patientName;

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
