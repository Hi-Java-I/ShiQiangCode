package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * @desc 创建或加入医助患者群dto
 *
 * @author xushaohua
 * @date 2022-1-4
 */
@Data
@Accessors(chain = true)
public class JoinGetDaGroupDTO {

    /**
     * 群主基本信息
     */
    @ApiModelProperty(value = "群主基本信息: 群主为患者",required = true)
    @Valid
    @NotNull(message = "群主(患者)基本信息不能为空")
    private GroupMemberDTO patientOwnerInfo;

    /**
     * 初始群成员信息
     */
    @ApiModelProperty(value = "医生助手信息",required = true)
    @Valid
    @NotNull(message = "医生助理基本信息不能为空")
    private GroupMemberDTO daInfo;

    /**
     * 医生信息-关联群私聊groupBusinessId
     */
    @ApiModelProperty(value = "医生信息",required = true)
    @Valid
    @NotNull(message = "医生信息")
    private GroupMemberDTO doctorInfo;

}
