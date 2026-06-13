package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class AppManageUserConfigRequest {

    @ApiModelProperty("APP终端CODE")
    private String appTerminalCode;

    @ApiModelProperty("应用CODE")
    private List<String> appBaseCodeList;

    @ApiModelProperty("应用用户类型")
    private Integer appUserRole;

    @ApiModelProperty("应用用户ID")
    private Long appUserId;
}
