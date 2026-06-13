package com.drstrong.health.message.model.response.middleground;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/3
 */
@Data
public class UserResponse {

    @ApiModelProperty(value = "用户id (健康的用户id)")
    private Integer userId;

    @ApiModelProperty(value = "用户名称")
    private String userName;
}
