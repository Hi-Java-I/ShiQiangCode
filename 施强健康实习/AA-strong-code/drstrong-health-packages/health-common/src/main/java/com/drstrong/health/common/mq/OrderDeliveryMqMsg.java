package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderDeliveryMqMsg extends BaseMessage{

    private Long ucDoctorId;
    private Long ucPatientId;
    private Long doctorId;
    private Long patientId;
    private Date receiverTime;
    private Long recomId;
    private String serialNumber;

}
