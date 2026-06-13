package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

@Data
@ApiModel("医生团队患者池入参")
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamPatientRequest {

    @Min(1)
    @ApiModelProperty(value = "当前页数", required = true)
    private Integer pageNo = 1;

    @Min(1)
    @ApiModelProperty(value = "每页条数", required = true)
    private Integer pageSize = 10;

    @ApiModelProperty(value = "医生团队ID")
    @NotNull(message = "医生团队ID不能为空")
    private Long teamId;

    @ApiModelProperty(value = "1-待接诊 2-已接诊 3-已拒诊")
    private Integer bindStatus;

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "医生或者患者姓名搜索")
    private String searchName;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "用户中心ID")
    private Long ucUserId;

}
