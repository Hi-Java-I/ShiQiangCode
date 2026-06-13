package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AppManageSaveOrUpdateRequest {

    @ApiModelProperty("应用主键ID")
    private Long appId;

    @ApiModelProperty("父级id")
    private Long parentId;

    @ApiModelProperty("应用名称")
    @NotBlank(message = "appName is null")
    @Length(max = 50, message = "appName max 50")
    private String appName;

    @ApiModelProperty("应用名称")
    @NotBlank(message = "appIcon is null")
    private String appIcon;

    @ApiModelProperty("APP终端CODE")
    @NotBlank(message = "appTerminalCode is null")
    private String appTerminalCode;

    @ApiModelProperty("应用分类 0：未知，1：公共，2：项目")
    @NotNull(message = "appClassification is null")
    private Integer appClassification;

    @ApiModelProperty("应用排序")
    @NotNull(message = "appSort is null")
    private Integer appSort;

    @ApiModelProperty("应用级别")
    @NotNull(message = "appLevel is null")
    private Integer appLevel;

    @ApiModelProperty("应用类别")
    private Integer apptype;

    @ApiModelProperty("应用备注")
    private String appDesc;

    @ApiModelProperty("启用状态 0：未启用，1：启用")
    @NotNull(message = "appEnabledStatus is null")
    private Integer appEnabledStatus;

}
