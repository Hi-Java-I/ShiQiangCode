package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("UserUnionIdVO")
public class UserUnionIdVO {

    @ApiModelProperty("用户中心id")
    private Long id;

    @ApiModelProperty("用户昵称")
    private String nickname;

    @ApiModelProperty("用户真实姓名")
    private String realName;

    @ApiModelProperty("微信唯一标识")
    private String unionId;

}
