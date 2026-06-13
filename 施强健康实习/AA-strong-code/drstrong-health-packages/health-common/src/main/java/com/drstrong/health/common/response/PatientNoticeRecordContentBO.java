package com.drstrong.health.common.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class PatientNoticeRecordContentBO implements Serializable {

    @ApiModelProperty("患者ucId")
    private String content;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("对象id  医生公告及门诊更新对应医生ucDoctorId, 医生团队相关对应doctorTeamId")
    private String extraInfo;


    @ApiModelProperty("患者ucId")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucId")
    private Long doctorId;

    @ApiModelProperty("doctorName")
    private String doctorName;

    @ApiModelProperty("agencyId")
    private Integer agencyId;

    @ApiModelProperty("projectCode")
    private String projectCode;

    @ApiModelProperty("projectCode")
    private String projectName;

    @ApiModelProperty("projectId")
    private Long projectId;

    @ApiModelProperty("doctorTeamLeaderName")
    private String doctorTeamLeaderName;

    @ApiModelProperty("doctorTeamPhoto")
    private String doctorTeamPhoto;

}
