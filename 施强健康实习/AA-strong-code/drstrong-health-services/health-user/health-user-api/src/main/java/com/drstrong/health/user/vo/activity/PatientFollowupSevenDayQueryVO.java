package com.drstrong.health.user.vo.activity;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName PatientFollowupSevenDayQueryVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/20 20:10
 */
@Data
@Builder
public class PatientFollowupSevenDayQueryVO implements Serializable {
    private static final long serialVersionUID = 202503202011523523L;

    private Long ucDoctorId;

    private Long ucPatientId;

    private Boolean checkFollowPhase;
}
