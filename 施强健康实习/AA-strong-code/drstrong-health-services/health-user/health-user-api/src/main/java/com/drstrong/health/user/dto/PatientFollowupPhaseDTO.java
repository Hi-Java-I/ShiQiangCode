package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * PatientFollowupPhaseDTO
 *
 * @author 吴恒
 * @since 2025-03-13 09:27:24
 */
@Data
public class PatientFollowupPhaseDTO implements Serializable {
    private static final long serialVersionUID = 219732814949644861L;

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
     * 临观组id
     */
    @ApiModelProperty(value = "临观组id")
    private Long observationGroupId;
    /**
     * 项目编码
     */
    private String projectCode;
    /**
     * 项目id
     */
    private Long projectId;
    /**
     * 患者ucUserId
     */
    @ApiModelProperty(value = "患者ucUserId")
    private Long ucPatientId;
    /**
     * 患者Id
     */
    @ApiModelProperty(value = "患者Id")
    private Long patientId;
    /**
     * 随访状态 0 待发送  1已发送 2已完成 (患者已填写)
     */
    @ApiModelProperty(value = "随访状态 0 待发送  1已发送 2已完成 (患者已填写)")
    private Integer phaseStatus;
    /**
     * 医生ucUserId
     */
    @ApiModelProperty(value = "医生ucUserId")
    private Long ucDoctorId;
    /**
     * 医生ucUserId
     */
    @ApiModelProperty(value = "医生ucUserId")
    private Long doctorId;
    /**
     * 阶段
     */
    @ApiModelProperty(value = "阶段")
    private Integer phase;
    /**
     * 量表填写记录id
     */
    @ApiModelProperty(value = "量表填写记录id")
    private Long scaleRecordId;
    /**
     * 量表id
     */
    @ApiModelProperty(value = "量表id")
    private Long scaleId;
    /**
     * 随访开始时间
     */
    @ApiModelProperty(value = "随访开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date phaseBeginTime;
    /**
     * 随访完成时间
     */
    @ApiModelProperty(value = "随访完成时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date phaseCompleteTime;

    /**
     * 随访预发送时间
     */
    @ApiModelProperty(value = "随访预发送时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date phasePreSendTime;

    /**
     * 不良反应
     */
    @ApiModelProperty(value = "不良反应")
    private Integer badnessFlag;

    /**
     * 量表接收人AccountTypeEnum 1 患者  2 医生
     */
    @ApiModelProperty(value = "量表接收人AccountTypeEnum 1 患者  2 医生")
    private Integer fillInType;

}

