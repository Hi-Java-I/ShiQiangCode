package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author devjys
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientDaGroupDTO {

    @NotNull(message = "医生用户中心id不能为空")
    @ApiModelProperty(value = "医生uc id，", required = true)
    private Long ucDoctorId;

    @NotEmpty(message = "医生姓名不能为空")
    @ApiModelProperty(value = "医生Name，", required = true)
    private String doctorName;

    @ApiModelProperty(value = "群主基本信息", required = true)
    @NotNull(message = "群主基本信息不能为空")
    private GroupMemberDTO ownerInfo;

    @ApiModelProperty(value = "医助信息", required = true)
    @NotNull(message = "医助信息不能为空")
    private GroupMemberDTO daInfo;

    @ApiModelProperty(value = "群组名称", required = false)
    private String groupName;

    @ApiModelProperty(value = "群最大成员数, 不传默认为50", required = false)
    private Integer maxMembers = 50;

}
