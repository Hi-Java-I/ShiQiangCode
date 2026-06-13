package com.drstrong.health.message.model.response.middleground;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/15
 */
@Data
public class UserQueryResponse {

    @ApiModelProperty(value = "组织id/标签id")
    private Integer orgId;

    @ApiModelProperty(value = "组织名称/标签名称")
    private String orgName;

    @ApiModelProperty(value = "用户id (健康的用户id)")
    private Integer userId;

    @ApiModelProperty(value = "用户名称")
    private String userName;
}
