package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author liping
 * @since 2022/6/14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel
public class DoctorAssistantStartConsultDTO {

    @ApiModelProperty("群组id")
    @NotEmpty(message = "医生id不能为空")
    private String groupId;

    @ApiModelProperty("问诊类型：问诊类型：0图文问诊、1音视频问诊")
    @NotNull(message = "医生id不能为空")
    private Integer consultType;

    @ApiModelProperty("医生用户中心id")
    @NotNull(message = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("医助用户中心id")
    private Long ucDoctorAssistantId;

    @ApiModelProperty("是否为医助发起的问诊：0否、1是")
    private Integer isDoctorAssistantStart;

    @ApiModelProperty(value = "就医记录id")
    private String patientDiseaseId;

}
