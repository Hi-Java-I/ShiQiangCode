package com.drstrong.health.user.dto.response.activity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ActivityJoinResponse {

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("项目编码")
    private String projectCode;

    @ApiModelProperty("项目名称")
    private String projectName;

    @ApiModelProperty("项目状态")
    private Integer projectStatus;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("开始时间")
    private String startTime;

    @ApiModelProperty("结束时间")
    private String endTime;

    @ApiModelProperty("用户类型")
    private Integer userType;

    @ApiModelProperty("用户id")
    private Long ucUserId;

    @ApiModelProperty("项目类型 ActivityProjectTypeEnum")
    private Integer projectType;

    @ApiModelProperty("加入时间")
    private Date joinTime;
}
