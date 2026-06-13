package com.drstrong.health.assistant.model.request;

import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author xuchenkang
 * @description RequireFollowTraceEventReq
 * @since 2024/12/12
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RequireFollowTraceEventReq implements Serializable {

    private String bussinessId;

    private String bussinessType;

    private String eventType;

    private PatientVO patientVO;

}
