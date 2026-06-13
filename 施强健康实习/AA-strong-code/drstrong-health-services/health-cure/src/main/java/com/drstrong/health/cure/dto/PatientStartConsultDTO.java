package com.drstrong.health.cure.dto;

import com.drstrong.health.common.dto.MedicalConditionDescriptionDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel
public class PatientStartConsultDTO {

    /**
     * 无群组时，传此id
     */
    public static final String DEFAULT_GROUP = "0";

    @ApiModelProperty("群组id")
    @NotEmpty(message = "群组id不能为空")
    private String groupId;

    @ApiModelProperty("问诊类型：问诊类型：0图文问诊、1音视频问诊 2电话问诊")
    @NotNull(message = "问诊类型不能为空")
    private Integer consultType;

    @ApiModelProperty("医生用户中心id")
    @NotNull(message = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("开启问诊后是否发送防疫消息 true-发送")
    private Boolean sendConsultMessage;

    @ApiModelProperty("是否免费问诊 true-免费")
    private Boolean priceFree;

    @ApiModelProperty("医生问诊配置ID")
    private Long consultConfigId;

    @ApiModelProperty("问诊ID(不为空表示是正在问诊中需进行续费问诊的场景)")
    private Long consultId;

    @ApiModelProperty("就诊人id")
    private Long patientProfileId;

    @ApiModelProperty("接听电话")
    private String phone;

    @ApiModelProperty("病情描述")
    private MedicalConditionDescriptionDTO conditionDescription;

    @ApiModelProperty("期望通话开始时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expectedStartTime;

    @ApiModelProperty("期望通话结束时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expectedEndTime;

    @ApiModelProperty("通话时间备注")
    private String talkTimeRemark;

}
