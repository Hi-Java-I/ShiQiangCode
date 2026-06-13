package com.drstrong.health.user.vo.activity;

import com.drstrong.health.user.dto.response.activity.ActivityCMSDoctorResponse;
import com.drstrong.health.user.dto.response.activity.ActivityCMSDoctorTeamResponse;
import com.drstrong.health.user.enums.ActivityProjectStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ActivityInfoVO {

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("项目标题")
    private String title;

    @ApiModelProperty("项目名")
    private String projectName;

    @ApiModelProperty("项目编码")
    private String projectCode;

    @ApiModelProperty("项目状态 0未开始 1进行中 2已结束")
    private Integer projectStatus;

    @ApiModelProperty("项目状态str")
    private String projectStatusStr;

    @ApiModelProperty("项目开始时间")
    private Date startTime;

    @ApiModelProperty("项目结束时间")
    private Date endTime;

    @ApiModelProperty("患者端登录页图片")
    private String projectImgUrl;

    @ApiModelProperty("医生端banner图片")
    private String projectDoctorImgUrl;

    @ApiModelProperty("医生端项目信息图片")
    private String projectInfoImgUrl;

    @ApiModelProperty("医生端注册页图片")
    private String projectDoctorRegisterImgUrl;

    @ApiModelProperty("医生端二维码")
    private String doctorQrcode;

    @ApiModelProperty("患者端二维码")
    private String patientQrcode;

    @ApiModelProperty("参与人数")
    private Integer joinNum;

    @ApiModelProperty("医生信息")
    private List<ActivityCMSDoctorResponse> doctorVOS;

    @ApiModelProperty("医生团队信息")
    private List<ActivityCMSDoctorTeamResponse> doctorTeamVOS;

    @ApiModelProperty("项目类型 ActivityProjectTypeEnum")
    private Integer projectType;

    @ApiModelProperty("数字营销全平台待办开关 0关闭 1开启")
    private Integer allBacklogFlag;

    @ApiModelProperty("是否展示邀请医生 0关闭 1开启")
    private Integer inviteDoctorFlag;


    public void setProjectStatus(Integer projectStatus) {
        this.projectStatus = projectStatus;
        this.projectStatusStr = ActivityProjectStatusEnum.getDescriptionByValue(projectStatus);
    }
}
