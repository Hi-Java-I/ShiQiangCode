package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivityFromQrCodeRequest {

    @ApiModelProperty("项目code")
    private String projectCode;

    @ApiModelProperty("机构id")
    private Long orgId;
}
