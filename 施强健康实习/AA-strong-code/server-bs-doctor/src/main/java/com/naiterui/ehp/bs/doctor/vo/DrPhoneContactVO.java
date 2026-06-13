package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

/**
 * 医生手机联系人VO
 * @author Amber
 * @since 1.0.0
 */
public class DrPhoneContactVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 3520782569440889463L;
    /**
     * id：<code>id</code>
     */
    private Long id;
    /**
     * 姓名：<code>name</code>
     */
    private String name;
    /**
     * 电话：<code>phone</code>
     */
    private String phone;

    /**
     * @return Long 取得域 id 的方法。
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id 对域 id 的设置方法.
     */
    public void setId(Long id) {
        this.id = id;
    }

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
