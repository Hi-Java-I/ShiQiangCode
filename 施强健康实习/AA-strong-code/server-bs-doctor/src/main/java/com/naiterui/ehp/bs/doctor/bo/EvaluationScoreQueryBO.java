package com.naiterui.ehp.bs.doctor.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EvaluationScoreQueryBO implements Serializable {

    /**
     * 医生id列表
     */
    private List<Long> doctorIds;

    /**
     * 评价开始时间
     */
    private LocalDateTime evaluateStartTime;

    /**
     * 评价结束时间
     */
    private LocalDateTime evaluateEndTime;
}
