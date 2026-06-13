package com.drstrong.health.message.model.response.middleground;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/3
 */
@Data
public class OrgAndUserResponse implements Serializable {

    private static final long serialVersionUID = -5267847447297789735L;

    @ApiModelProperty(value = "组织对象/标签对象")
    private List<OrgCountResponse> orgList;

    @ApiModelProperty(value = "当前组织/标签下用户对象")
    private List<UserResponse> userList;

}
