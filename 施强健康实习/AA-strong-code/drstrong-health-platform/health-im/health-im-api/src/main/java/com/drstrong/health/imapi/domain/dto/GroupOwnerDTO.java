package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author lx
 * @date 2021/11/2 17:37
 */
@Data
public class GroupOwnerDTO {

    @ApiModelProperty("群主类型：0患者，1医生，6医助")
    @NotNull(message = "群主类型：0患者，1医生，6医助")
    private Integer userType;

    @ApiModelProperty("群主旧id")
    @NotNull(message = "群主旧id不能为空")
    private Long oldUserId;
    /**
     * 群主用户中心id
     */
    @ApiModelProperty("群主用户中心id")
    @NotNull(message = "群主用户中心id不能为空")
    private Long ucUserId;

    /**
     * 群组姓名
     */
    @ApiModelProperty("群主姓名")
    @NotEmpty(message = "群主姓名不能为空")
    private String username;

    /**
     * 群主头像地址
     */
    @ApiModelProperty("群主头像地址")
    @NotEmpty(message = "群主头像地址不能为空")
    private String headUrl;


    @ApiModelProperty("团队id")
    @NotNull(message = "团队id")
    private Long teamId;


    @ApiModelProperty("团队名称")
    @NotEmpty(message = "团队名称不能为空")
    private String teamName;

}
