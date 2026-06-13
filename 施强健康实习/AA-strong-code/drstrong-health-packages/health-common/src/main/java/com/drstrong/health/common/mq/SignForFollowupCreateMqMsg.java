package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignForFollowupCreateMqMsg extends BaseMessage {

    private Long ucPatientId;

    private Long ucDoctorId;

    private Long medicationPlanId;

    private String serialNumber;

}
