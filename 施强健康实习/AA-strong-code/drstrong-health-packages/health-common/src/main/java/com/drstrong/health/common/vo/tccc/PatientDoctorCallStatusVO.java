package com.drstrong.health.common.vo.tccc;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatientDoctorCallStatusVO implements Serializable {

    /**
     * 是否通话中
     */
    private Boolean isInCall;

    /**
     * 有效通话记录
     */
    private Boolean validCallRecords;

    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 通话时长
     */
    private Long callDuration;

}

