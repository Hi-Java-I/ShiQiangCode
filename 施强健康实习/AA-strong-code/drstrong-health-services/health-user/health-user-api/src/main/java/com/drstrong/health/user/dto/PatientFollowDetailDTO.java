package com.drstrong.health.user.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * PatientFollowupPhaseDTO
 *
 * @author 吴恒
 * @since 2025-03-13 09:27:24
 */
@Data
public class PatientFollowDetailDTO implements Serializable {
    private static final long serialVersionUID = 219732814949644861L;
    /**
     * 临观组id
     */
    @ApiModelProperty(value = "临观组id")
    private Long observationGroupId;

    /**
     * 临观组id
     */
    @ApiModelProperty(value = "临观组名称")
    private String observationGroupName;

    /**
     * 随访周期开始时间
     */
    @ApiModelProperty(value = "随访周期开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date phaseBeginTime;
    /**
     * 随访周期结束时间
     */
    @ApiModelProperty(value = "随访周期开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date phaseCompleteTime;

    @ApiModelProperty(value = "随访阶段")
    private List<PatientFollowPhaseDetailDTO> patientFollowPhaseDetailDTOS;

    @ApiModelProperty(value = "医生量表")
    private List<DoctorFollowPhaseDetailDTO> doctorFollowPhaseDetailDTOS;

    @ApiModelProperty("是否展示医生量表")
    private Boolean showDoctorScale;

    /**
     * 患者名称
     */
    @ApiModelProperty(value = "患者名称")
    private String patientName;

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
     * 医生ucUserId
     */
    @ApiModelProperty(value = "医生ucUserId")
    private Long ucDoctorId;
    /**
     * 医生Id
     */
    @ApiModelProperty(value = "医生Id")
    private Long doctorId;
    /**
     * 项目编码
     */
    @ApiModelProperty(value = "项目编码")
    private String projectCode;

    @ApiModelProperty(value = "是否展示拍照上传按钮")
    private Boolean showPhotoButton;


}

