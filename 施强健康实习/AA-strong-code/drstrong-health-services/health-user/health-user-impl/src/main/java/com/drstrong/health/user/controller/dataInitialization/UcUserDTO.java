package com.drstrong.health.user.controller.dataInitialization;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/3/22
 */
@Data
public class UcUserDTO {

    /**
     * 主键
     */
    private Long id;
    /**
     * 联系电话
     */
    private String mobile;
    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 手机密文
     */
    private String encryptMobile;
    /**
     * 身份证密文
     */
    private String encryptIdCard;

    private Integer flag;
}
