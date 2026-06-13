package com.drstrong.health.user.dto.request.activity;

import com.drstrong.health.user.dto.PatientFollowPhaseDetailDTO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientInfoVO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @ClassName ActivityPhaseExecuteRuleRequest
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/21 17:32
 */
@Data
public class ActivityPhaseExecuteRuleRequest implements Serializable {
    private static final long serialVersionUID = 202504211733523523L;

    private Map<String, List<PatientFollowPhaseDetailDTO>> initializationPhaseMap;

    private String projectCode;

    private List<ActivityProjectPatientInfoVO> patientList;
}
