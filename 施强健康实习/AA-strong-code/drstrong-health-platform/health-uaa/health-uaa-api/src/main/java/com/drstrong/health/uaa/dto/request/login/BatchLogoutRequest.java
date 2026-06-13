package com.drstrong.health.uaa.dto.request.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class BatchLogoutRequest {
    @ApiModelProperty(value = "账号类别 1 患者 2 医生 3 医助")
    private Integer accountType;
    @ApiModelProperty(value = "用户中心ID列表")
    private List<Long> ucUserIds;
}
