package com.drstrong.health.uaa.dto.request.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class LoginRequest {
    @NotNull(message = "账号类别不能为空")
    @ApiModelProperty(value = "账号类别 1 患者 2 医生 3 销售 4 医助 5 合作医院  7医生辅助账号", required = true)
    private Integer accountType;

    @ApiModelProperty(value = "设备sn App必传", required = false)
    private String deviceSN;
}
