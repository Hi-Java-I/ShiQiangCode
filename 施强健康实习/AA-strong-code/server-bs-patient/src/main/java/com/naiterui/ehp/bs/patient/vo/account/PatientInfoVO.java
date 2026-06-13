/**
 *
 */
package com.naiterui.ehp.bs.patient.vo.account;

import com.naiterui.ehp.bs.patient.utils.StringUtil;

/**
 * 患者基础信息VO(供CRM使用)
 * @author fangguanhong
 * @since 1.0.0
 */
public class PatientInfoVO {

    /** 动作状态：是 */
    public static final int ACTION_STATUS_YEAH = 1;
    /** 动作状态：否 */
    public static final int ACTION_STATUS_NO = 0;

    /** 饮酒状态：从不 */
    public static final int DRINK_STATUS_NEVER = 0;
    /** 饮酒状态：偶尔 */
    public static final int DRINK_STATUS_OCCASIONALLY = 1;
    /** 饮酒状态：经常 */
    public static final int DRINK_STATUS_OFTEN = 2;
    /** 饮酒状态：每天 */
    public static final int DRINK_STATUS_EVERYDAY = 3;

    /** 吸烟状态：已戒烟 */
    public static final int SMOK_STATUS_HAS_QUIT = 0;
    /** 吸烟状态：吸烟 */
    public static final int SMOK_STATUS_SMOK = 1;
    /** 吸烟状态：不吸烟 */
    public static final int SMOK_STATUS_NO_SMOK = 2;

    /** 过敏药物状态：无 */
    public static final int ALLERGY_STATUS_NO = 0;
    /** 过敏药物状态：有 */
    public static final int ALLERGY_STATUS_YEAH = 1;

    /**
     * 患者姓名：<code>name</code>
     */
    private String name;
    /**
     * 患者手机号：<code>phone</code>
     */
    private String phone;
    /**
     * 年龄：<code>age</code>
     */
    private Integer age;
    /**
     * 性别：<code>gender</code>
     */
    private String gender;
    /**
     * 体重：<code>weight</code>
     */
    private Integer weight;
    /**
     * 饮酒史(0,无；1,有)：<code>drinkStatus</code>
     */
    private Integer drinkStatus;
    /**
     * 吸烟史(0,无；1,有)：<code>smokeStatus</code>
     */
    private Integer smokeStatus;
    /**
     * 过敏史(0,无；1,有)：<code>allergyStatus</code>
     */
    private Integer allergyStatus;

    /**
     * @return String 取得域 name 的方法。
     */
    public String getName() {
        return this.name;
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
        return StringUtil.securePhone(phone);
    }

    /**
     * @param phone 对域 phone 的设置方法.
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * @return Integer 取得域 age 的方法。
     */
    public Integer getAge() {
        return this.age;
    }

    /**
     * @param age 对域 age 的设置方法.
     */
    public void setAge(Integer age) {
        this.age = age;
    }

    /**
     * @return String 取得域 gender 的方法。
     */
    public String getGender() {
        return this.gender;
    }

    /**
     * @param gender 对域 gender 的设置方法.
     */
    public void setGender(String gender) {
        this.gender = gender;
    }

    /**
     * @return Integer 取得域 weight 的方法。
     */
    public Integer getWeight() {
        return this.weight;
    }

    /**
     * @param weight 对域 weight 的设置方法.
     */
    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    /**
     * @return Integer 取得域 drinkStatus 的方法。
     */
    public Integer getDrinkStatus() {
        return this.drinkStatus;
    }

    /**
     * @param drinkStatus 对域 drinkStatus 的设置方法.
     */
    public void setDrinkStatus(Integer drinkStatus) {
        this.drinkStatus = drinkStatus;
    }

    /**
     * @return Integer 取得域 smokeStatus 的方法。
     */
    public Integer getSmokeStatus() {
        return this.smokeStatus;
    }

    /**
     * @param smokeStatus 对域 smokeStatus 的设置方法.
     */
    public void setSmokeStatus(Integer smokeStatus) {
        this.smokeStatus = smokeStatus;
    }

    /**
     * @return Integer 取得域 allergyStatus 的方法。
     */
    public Integer getAllergyStatus() {
        return this.allergyStatus;
    }

    /**
     * @param allergyStatus 对域 allergyStatus 的设置方法.
     */
    public void setAllergyStatus(Integer allergyStatus) {
        this.allergyStatus = allergyStatus;
    }
}
