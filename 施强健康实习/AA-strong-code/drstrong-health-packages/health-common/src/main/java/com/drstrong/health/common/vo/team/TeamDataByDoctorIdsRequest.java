package com.drstrong.health.common.vo.team;

import lombok.Data;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/20
 */
@Data
public class TeamDataByDoctorIdsRequest extends TeamDataRequest {

    private List<Long> doctorIds;
}
