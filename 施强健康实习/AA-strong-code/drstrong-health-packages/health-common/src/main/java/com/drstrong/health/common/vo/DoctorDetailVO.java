package com.drstrong.health.common.vo;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.Data;

/**
 * 医生信息Vo
 *
 * @version 2015年6月21日 上午11:07:47 by Amber
 * @Description 医生基础信息，用于前端显示
 */
@Data
@ApiModel(value = "DoctorVO", description = "医生对象")
@JsonInclude(Include.NON_NULL)
public class DoctorDetailVO implements Serializable {

    private static final long serialVersionUID = -408710657699998137L;

    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心 id")
    private Long doctorUserId;

    @ApiModelProperty(value = "互联网医院id")
    private Integer agencyId;

    @ApiModelProperty(value = "医生姓名")
    private String name = "";

    @ApiModelProperty(value = "医生头像")
    private String photo = "";

    private String photoStr = "";

    @ApiModelProperty(value = "医生所在科室")
    private Integer departmentId;

    private String department;

    @ApiModelProperty(value = "医生职称")
    private String title = "";

    @ApiModelProperty(value = "医生职称Id")
    private Integer titleId;

    @ApiModelProperty(value = "医生所在医院")
    private String hospital = "";

    private Integer hospitalId;

    @ApiModelProperty(value = "擅长")
    private String expertise = "";
    @ApiModelProperty(value = "医生团队id")
    private Long doctorTeamId;

    @ApiModelProperty(value = "医生团队简介")
    private String teamIntroduction;

    @ApiModelProperty(value = "类型 2-医生，101-医生团队")
    private Integer type;

    @ApiModelProperty(value = "团队头像")
    private String doctorTeamPhoto;

    @ApiModelProperty(value = "群聊医生名称")
    private String groupName = "";

    @ApiModelProperty(value = "立即咨询按钮标识 0-立即免费咨询 1-立即咨询")
    private Integer buttonIdentifier = 0;

    @ApiModelProperty(value = "项目编码")
    private String projectCode;

}
