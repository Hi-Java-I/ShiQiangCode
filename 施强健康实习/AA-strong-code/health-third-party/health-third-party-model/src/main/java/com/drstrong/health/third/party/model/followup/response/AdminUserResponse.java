package com.drstrong.health.third.party.model.followup.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
@ApiModel("管理员出参")
public class AdminUserResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("账号")
    private String userName;

    @ApiModelProperty("密码")
    private String password;
}
