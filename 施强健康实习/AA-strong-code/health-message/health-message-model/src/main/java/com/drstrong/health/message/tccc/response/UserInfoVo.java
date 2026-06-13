package com.drstrong.health.message.tccc.response;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


@Data
public class UserInfoVo implements Serializable {
    private static final long serialVersionUID = 1;

    @ApiModelProperty("员工姓名")
    private String trueName;

    @ApiModelProperty("员工档案号")
    private String staffSn;

    @ApiModelProperty("岗位名称")
    private String jobName;

    @ApiModelProperty("部门名称")
    private String dptName;

    @ApiModelProperty("大区名称")
    private String majorAreaName;

    @ApiModelProperty("分公司名称")
    private String branchOfficeName;

}
