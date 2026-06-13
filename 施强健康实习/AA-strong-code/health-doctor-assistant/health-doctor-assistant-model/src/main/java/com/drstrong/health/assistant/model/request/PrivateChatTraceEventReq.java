package com.drstrong.health.assistant.model.request;

import com.drstrong.health.assistant.model.dto.RequireFollowHitSceneDTO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author xuchenkang
 * @description RequireFollowTraceEventReq
 * @since 2024/12/12
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PrivateChatTraceEventReq implements Serializable {

    private Long ucPatientId;

    private Long ucDoctorId;

    private String bussinessId;

    private String bussinessType;

    private String eventType;

    private Integer WorkOrderType;

    private List<RequireFollowHitSceneDTO> requireFollowHitSceneDTOS;

}
