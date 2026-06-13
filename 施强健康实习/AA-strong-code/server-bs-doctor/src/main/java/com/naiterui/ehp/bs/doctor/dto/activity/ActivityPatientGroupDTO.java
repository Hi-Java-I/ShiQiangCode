package com.naiterui.ehp.bs.doctor.dto.activity;

import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @since 2023/4/19
 */
@Data
public class ActivityPatientGroupDTO {

    private Long activityId;

    private Long patientId;

    private Date joinGroupAt;

    private Date quitGroupAt;

    private Integer groupStatus;

    private Integer caseStatus;

    private Integer effective;

}
