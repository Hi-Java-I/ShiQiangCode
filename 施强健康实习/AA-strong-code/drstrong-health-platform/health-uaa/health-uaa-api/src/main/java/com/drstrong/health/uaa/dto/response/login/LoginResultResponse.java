package com.drstrong.health.uaa.dto.response.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class LoginResultResponse {
    @ApiModelProperty("token")
    private String token;

    @ApiModelProperty("是否需要设置密码, 0 否 1 是")
    private boolean needSetPwd;

    @ApiModelProperty("是否需要设置手机, 0 否 1 是")
    private boolean needSetPhone;

    @ApiModelProperty("微信授权绑定手机需回传服务端的授权码")
    private String authCode;

    // 因小程序版本和V2.1.9环信同账号问题解决，ios已经提审，规定这礼拜上线，因此在不改动IOS代码的前提下，后端尽量兼容客户端。。。。。因此环信ID和用户中心ID取名会有歧义。。
    @ApiModelProperty("环信用户ID")
    private String userId;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;

    @ApiModelProperty("是否为新用户")
    private boolean isNewRoleUser;

    @ApiModelProperty("权限信息")
    private List<String> permissions;

    private String erpId;

    private String userName;

    private Long letaoUserId;
}
