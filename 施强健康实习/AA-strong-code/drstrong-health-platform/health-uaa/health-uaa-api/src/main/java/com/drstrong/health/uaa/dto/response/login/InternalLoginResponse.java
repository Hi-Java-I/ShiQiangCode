package com.drstrong.health.uaa.dto.response.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InternalLoginResponse {
    @ApiModelProperty("token")
    private String token;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;

    @ApiModelProperty("环信用户ID")
    private String emUserId;
}
