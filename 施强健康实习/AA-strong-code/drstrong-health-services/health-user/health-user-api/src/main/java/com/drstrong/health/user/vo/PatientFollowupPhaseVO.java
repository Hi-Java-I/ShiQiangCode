package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * PatientFollowupPhaseVO
 *
 * @author 吴恒
 * @since 2025-03-13 09:27:24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientFollowupPhaseVO implements Serializable {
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
     * 随访开始时间
     */
    @ApiModelProperty(value = "随访开始时间")
    private Date phaseBeginTime;
    /**
     * 随访完成时间
     */
    @ApiModelProperty(value = "随访完成时间")
    private Date phaseCompleteTime;
    /**
     * 量表预发送时间
     */
    @ApiModelProperty(value = "量表预发送时间")
    private Date phasePreSendTime;
    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private Long createdBy;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;
    /**
     * 修改人
     */
    @ApiModelProperty(value = "修改人")
    private Long changedBy;
    /**
     * 修改时间
     */
    @ApiModelProperty(value = "修改时间")
    private Date changedAt;



}

