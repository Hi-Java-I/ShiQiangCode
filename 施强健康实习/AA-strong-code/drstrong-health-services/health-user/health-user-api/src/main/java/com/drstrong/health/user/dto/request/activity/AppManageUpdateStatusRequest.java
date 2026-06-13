package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AppManageUpdateStatusRequest {

    @ApiModelProperty("应用主键ID")
    @NotNull(message = "appId is null")
    private Long appId;

    @ApiModelProperty("启用状态 0：未启用，1：启用")
    @NotNull(message = "appEnabledStatus is null")
    private Integer appEnabledStatus;

}
