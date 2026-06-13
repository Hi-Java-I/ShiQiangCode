package com.drstrong.health.common.vo.activityGroup;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Accessors(chain = true)
@Data
public class ActivityProjectDoctorInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "所有加入项目的医生IDS")
    private List<Long> allDoctorIds = new ArrayList<>();

    @ApiModelProperty(value = "所有加入项目的医生UC IDs")
    private List<Long> allUcDoctorIds = new ArrayList<>();

    @ApiModelProperty(value = "通过医生团队加入项目的医生UC IDs")
    private List<Long> teamTypeUcDoctorIds = new ArrayList<>();

    @ApiModelProperty(value = "直接医生加入项目 医生UCIDs")
    private List<Long> doctorTypeUcDoctorIds = new ArrayList<>();

    @ApiModelProperty(value = "医生团队IDS 已过滤掉解散的团队")
    private List<Long> doctorTeamIds = new ArrayList<>();

}
