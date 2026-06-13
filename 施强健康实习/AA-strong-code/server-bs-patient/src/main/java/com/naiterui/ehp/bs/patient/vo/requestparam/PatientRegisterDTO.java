package com.naiterui.ehp.bs.patient.vo.requestparam;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * 注册请求类
 *
 * @author xushaohua
 * @date 2023/1/17
 * @since 1.0.0
 */
@Data
public class PatientRegisterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 注册类型  0：微信  1：支付宝
     */
    private int registerType;

    /**
     * 患者环信账号id
     */
    @NotEmpty(message = "环信账号不能为空")
    private String emUserId;

}
