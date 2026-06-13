package com.drstrong.health.third.party.model.followup.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OrgConfigByValueResponse {
    @ApiModelProperty("logo")
    private String logo;

    @ApiModelProperty("机构名称")
    private String systemName;

    @ApiModelProperty("登陆logo")
    private String loginLogo;
}
