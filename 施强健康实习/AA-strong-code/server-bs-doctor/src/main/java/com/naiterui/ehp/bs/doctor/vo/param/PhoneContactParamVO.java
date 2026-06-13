package com.naiterui.ehp.bs.doctor.vo.param;

import java.io.Serializable;

/**
 * 手机联系人参数实体
 * @author Amber
 * @since 1.0.0
 */
public class PhoneContactParamVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 2346463268670551624L;
    // 姓名
    private String name;
    // 手机号
    private String phone;

    /**
     * @return String 取得域 name 的方法。
     */
    public String getName() {
        return name;
    }

    /**
     * @param name 对域 name 的设置方法.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return String 取得域 phone 的方法。
     */
    public String getPhone() {
        return phone;
    }

    /**
     * @param phone 对域 phone 的设置方法.
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

}
