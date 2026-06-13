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
public class OrgAndUserInfoResponse implements Serializable {

    private static final long serialVersionUID = 8916901197616999806L;

    @ApiModelProperty(value = "组织对象/标签对象")
    private List<OrgResponse> orgList;

    @ApiModelProperty(value = "当前组织/标签下用户对象")
    private List<UserResponse> userList;
}
