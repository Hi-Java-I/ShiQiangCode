package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @desc 创建或加入医助患者群dto
 *
 * @author xushaohua
 * @date 2022-1-4
 */
@Data
@Accessors(chain = true)
public class DaJoinGroupDTO {

    /**
     * 群组id
     */
    @ApiModelProperty(value = "群组id",required = true)
    @NotNull(message = "群组id")
    private String groupId;

    /**
     * 医生助手用户中心id
     */
    @ApiModelProperty(value = "医生助手用户中心id",required = true)
    @NotNull(message = "医生助手用户中心id")
    private Long ucUserId;

    /**
     * 医助姓名
     */
    @ApiModelProperty(value = "医助姓名",required = true)
    @NotNull(message = "医助姓名")
    private String username;

    /**
     * 医助头像
     */
    @ApiModelProperty(value = "医助头像",required = true)
    @NotNull(message = "医助头像")
    private String headUrl;

    /**
     * 角色类型
     */
    @ApiModelProperty(value = "角色类型", required = false)
    private Integer roleType;
}
