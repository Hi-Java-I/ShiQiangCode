package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @desc 群组管理DTO
 *
 * @author xushaohua
 * @date 2021-8-5
 */
@Data
@Accessors(chain = true)
public class GroupIdsVO {

    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生id",required = true)
    @NotNull(message = "医生id不能为空")
    private Long ucDoctorId;

    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id",required = true)
    private Long ucPatientId;

    /**
     * 群聊id
     */
    @ApiModelProperty(value = "群聊id",required = true)
    private String groupId;
}
