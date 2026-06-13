package com.drstrong.health.uaa.domain.login;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResult {
    // token
    private String token;
    // 是否需要设置密码
    private boolean needSetPwd;
    // 是否需要设置手机
    private boolean needSetPhone;

    private String authCode;

    private Long ucUserId;

    private boolean isNewRoleUser;

    private List<String> permissions;

    public LoginResult(String token, boolean needSetPwd, boolean needSetPhone, Long ucUserId) {
        this.token = token;
        this.needSetPwd = needSetPwd;
        this.needSetPhone = needSetPhone;
        this.ucUserId = ucUserId;
        this.isNewRoleUser = false;
    }

    public LoginResult(String token, boolean needSetPwd, boolean needSetPhone, Long ucUserId, boolean isNewRoleUser) {
        this.token = token;
        this.needSetPwd = needSetPwd;
        this.needSetPhone = needSetPhone;
        this.ucUserId = ucUserId;
        this.isNewRoleUser = isNewRoleUser;
    }

    public LoginResult(String token, boolean needSetPwd, boolean needSetPhone, Long ucUserId, boolean isNewRoleUser, List<String> permissions) {
        this.token = token;
        this.needSetPwd = needSetPwd;
        this.needSetPhone = needSetPhone;
        this.ucUserId = ucUserId;
        this.isNewRoleUser = isNewRoleUser;
        this.permissions = permissions;
    }



    public LoginResult(String token, boolean needSetPwd, boolean needSetPhone, String authCode, Long ucUserId) {
        this.token = token;
        this.needSetPwd = needSetPwd;
        this.needSetPhone = needSetPhone;
        this.authCode = authCode;
        this.ucUserId = ucUserId;
        this.isNewRoleUser = false;
    }
}
