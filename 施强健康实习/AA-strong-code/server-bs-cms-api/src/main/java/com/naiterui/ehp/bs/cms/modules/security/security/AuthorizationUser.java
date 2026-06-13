package com.naiterui.ehp.bs.cms.modules.security.security;

import javax.validation.constraints.NotEmpty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthorizationUser {

    @NotEmpty(message = "账户不能为null")
    private String username;

    @NotEmpty(message = "密码不能为null")
    private String password;

    /**
     * 验证码
     */
    private String code;

    private String uuid = "";

    @Override
    public String toString() {
        return "{username=" + username + ", password= ******}";
    }

}
