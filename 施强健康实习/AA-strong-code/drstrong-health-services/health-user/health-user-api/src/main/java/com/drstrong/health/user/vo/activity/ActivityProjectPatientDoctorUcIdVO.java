package com.drstrong.health.user.vo.activity;

import com.drstrong.health.user.dto.PatientFollowPhaseDetailDTO;
import lombok.Data;

import java.util.List;

/**
 * @ClassName ActivityProjectPatientInfoVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/15 19:20
 */
@Data
public class ActivityProjectPatientDoctorUcIdVO {
    /**
     * 医生ucId
     */
    private List<Long> ucDoctorId;
    /**
     * 患者ucId
     */
    private List<Long> ucPatientId;
}
