package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel("医生团队数据-病例分享明细列表")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamPatientCaseResponse {

    @ApiModelProperty(value = "问诊id")
    private Long patientCaseInfoId;

    @ApiModelProperty(value = "业务ID")
    private String businessId;

    @ApiModelProperty(value = "医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "患者ucId")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生头像")
    private String doctorHeadImg;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者真实姓名")
    private String patientName;

    @ApiModelProperty(value = "患者昵称")
    private String nickName;

    @ApiModelProperty(value = "展示的 患者姓名")
    private String formatPatientName;

    @ApiModelProperty(value = "分享时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date shareTime;

    @ApiModelProperty(value = "审核人ucId")
    private Long reviewerUcUserId;

    @ApiModelProperty(value = "审核人角色")
    private Integer reviewerRole;

    @ApiModelProperty(value = "审核人员")
    private String reviewName;

    @ApiModelProperty("业务状态：问诊状态值：1-进行中  2-已完成  3-超时退款   处方状态值：0-未购买 1-已购买 2-已售后   案例分享状态值：0-待审核  1-已审核")
    private Integer businessStatus;

    @ApiModelProperty("业务状态：问诊状态值：1-进行中  2-已完成  3-超时退款   处方状态值：0-未购买 1-已购买 2-已售后   案例分享状态值：0-待审核  1-已审核")
    private String businessStatusValue;

}
