package com.drstrong.health.cure.dto;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author wuheng
 * 取消预约挂号入参
 */
@Data
@ApiModel
public class CancelApointRegisterReqDTO implements Serializable {

    private static final long serialVersionUID = -7331107848024937978L;

    @ApiModelProperty("预约单ID")
    @NotNull(message = "预约单ID不能为空")
    private Long reserveId;

    @ApiModelProperty("黑名单内容")
    private String blacklistContent;
    @ApiModelProperty("就诊须知")
    private String medicalNotice;

    @ApiModelProperty("医院id")
    private Long hospitalId;

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;
}
