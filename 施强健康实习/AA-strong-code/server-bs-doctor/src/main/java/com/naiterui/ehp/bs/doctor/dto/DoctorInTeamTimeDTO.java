package com.naiterui.ehp.bs.doctor.dto;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/14
 */
@Data
public class DoctorInTeamTimeDTO {

    private Long doctorId;

    private Long teamId;

    private String startTime;

    private String endTime;
}
