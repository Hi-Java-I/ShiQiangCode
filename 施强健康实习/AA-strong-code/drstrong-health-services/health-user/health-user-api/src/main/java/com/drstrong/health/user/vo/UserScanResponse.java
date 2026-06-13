package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class UserScanResponse {

    @ApiModelProperty("受邀者ID")
    private String inviteeUnionId;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("邀请者ID（医生用户中心id）")
    private Long inviterId;

}
