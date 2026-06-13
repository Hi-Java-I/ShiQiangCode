package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * PatientFollowupQueryDTO
 *
 * @author 吴恒
 * @since 2025-03-13 09:27:24
 */
@Data
@Accessors(chain = true)
public class PatientFollowupQueryDTO implements Serializable {
    private static final long serialVersionUID = 219732814949644861L;
    /**
     * 临观组id
     */
    @ApiModelProperty(value = "临观组id")
    private Long observationGroupId;
    /**
     * 患者Id
     */
    @ApiModelProperty(value = "患者Id")
    private Long patientId;
    /**
     * 患者Id
     */
    @ApiModelProperty(value = "医生Id")
    private Long doctorId;
    /**
     * 阶段
     */
    @ApiModelProperty(value = "阶段")
    private Integer phase;
    /**
     * 项目编码
     */
    @ApiModelProperty(value = "项目编码")
    private String projectCode;
    /**
     * 量表接收人AccountTypeEnum 1 患者  2 医生
     */
    @ApiModelProperty(value = "量表接收人AccountTypeEnum 1 患者  2 医生")
    private Integer fillInType;
}

