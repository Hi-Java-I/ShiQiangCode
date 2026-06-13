package com.naiterui.ehp.bs.cms.modules.security.security;

import java.io.Serializable;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthenticationInfo implements Serializable {

    private static final long serialVersionUID = -4665779582571616518L;

    /**
     * header 中名称
     */
    private final String headerName;

    /**
     * 用户token
     */
    private final String token;

    private final JwtUser user;

    private final String ucToken;

    public AuthenticationInfo(String headerName, String token, JwtUser user) {
        this.headerName = headerName;
        this.token = token;
        this.user = user;
        this.ucToken = CharSequenceUtil.EMPTY;
    }

}
