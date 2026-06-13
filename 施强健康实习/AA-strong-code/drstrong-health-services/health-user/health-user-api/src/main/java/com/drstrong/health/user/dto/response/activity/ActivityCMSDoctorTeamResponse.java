package com.drstrong.health.user.dto.response.activity;

import lombok.Data;

@Data
public class ActivityCMSDoctorTeamResponse {

    private Long teamId;

    private Long leaderId;

    private String teamName;

    private String leaderName;

}
