package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class InitprojectAffiliationRequest {

    @ApiModelProperty("权限")
    @NotEmpty(message = "权限不能为空")
    private String permission;

    @ApiModelProperty("被处理项目ids")
    private List<Long> projectIds;

}
