package com.naiterui.ehp.bs.cms.modules.security.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;

@Getter
@AllArgsConstructor
public class AuthenticationInfoVO implements Serializable {

    private static final long serialVersionUID = -4665779582571616518L;

    private Long userId;

    private String mobile;


}
