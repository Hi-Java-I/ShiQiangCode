package com.naiterui.ehp.bs.cms.modules.security.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 验证码
 */
@Data
@AllArgsConstructor
public class ImgResult {

    private String img;

    private String uuid;

}
