package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel("手动添加上级专家")
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamAddInstructorRequest {

    @ApiModelProperty(value = "医生团队ID")
    @NotNull(message = "医生团队ID不能为空")
    private List<Long> teamIds;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

}
