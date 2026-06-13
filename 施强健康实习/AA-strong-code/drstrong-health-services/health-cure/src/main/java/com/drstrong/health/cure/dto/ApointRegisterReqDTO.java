package com.drstrong.health.cure.dto;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * @author wuheng
 * 预约挂号入参
 */
@Data
@ApiModel
public class ApointRegisterReqDTO implements Serializable {

    private static final long serialVersionUID = 3363499039117069557L;

    @ApiModelProperty("排班ID")
    @NotEmpty(message = "排班ID不能为空")
    private String shiftScheduleId;
    @ApiModelProperty("号源序号")
    @NotEmpty(message = "号源序号不能为空")
    private String registrationNumber;
    @ApiModelProperty("医生的ucUserId-优先传参")
    private Long ucDoctorId;
    @ApiModelProperty("医生ID")
    private Long doctorId;
    @ApiModelProperty("患者id")
    @NotNull(message = "患者id不能为空")
    private Long patientId;
    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;
    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;
    @ApiModelProperty("预约时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm",timezone = "GMT+8")
    @NotNull(message = "预约时间不能为空")
    private Date reserveDate;
    @ApiModelProperty("科室名称")
    @NotEmpty(message = "科室不能为空")
    private String departmentName;
    @ApiModelProperty("上午下午ID  0-上午 1-下午")
    @NotEmpty(message = "上下午不能为空")
    private String amPmId;
    @ApiModelProperty("时间段")
    @NotEmpty(message = "时间段不能为空")
    private String visitTimeSlot;

    @ApiModelProperty("医院id")
    private Long hospitalId;

}
