package com.drstrong.health.uaa.alipay.result;

import lombok.Data;

import java.io.Serializable;

/**
 * 解密支付宝得到的结果
 *
 * @author xushaohua
 * @date 2022-1-13
 */
@Data
public class DecryptMobileResult implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * code
     */
    private String code;

    /**
     * msg
     */
    private String msg;

    /**
     * mobile
     */
    private String mobile;
}
