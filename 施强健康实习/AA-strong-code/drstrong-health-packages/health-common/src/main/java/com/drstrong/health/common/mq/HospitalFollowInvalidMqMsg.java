package com.drstrong.health.common.mq;

import com.drstrong.health.common.response.hospital.followup.HospitalFollowupWorkOrderMsgResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 随访计划失效mq
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalFollowInvalidMqMsg extends BaseMessage {

    /**
     * 随访计划
     */
    private Long patientPlanId;

    private Long ucPatientId;


    @Override
    public String getSerialNumber() {
        return null;
    }
}
