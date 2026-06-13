package com.naiterui.ehp.bs.doctor.request;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/5/10
 */
@Data
public class DoctorInTeamTimeListRequest {

    List<Long> teamIds;
    Date startTime;
    Date endTime;
}
