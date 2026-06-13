package com.naiterui.ehp.bs.patient.vo.patient;

import javax.persistence.Transient;

import org.apache.commons.lang3.StringUtils;

import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bs.patient.utils.StringUtil;

public class SimpleInfo implements java.io.Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 5649913371350578558L;

    /**
     * 患者ID
     */
    private long id;
    /**
     * 真实姓名
     */
    private String name;
    /**
     * 头像
     */
    private String photo;
    /**
     * 性别
     */
    private Integer gender;

    /**
     * 年龄
     */
    private Integer age;
    /**
     * 电话
     */
    private String phone;

    /**
     * 余额
     */
    private int balance;

    /**
     * 积分
     */
    private int pointNum;

    /**
     * 优惠券
     */
    private int couponNum;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        if (StringUtils.isEmpty(name)) {
            name = "互联网医院患者";
        }
        this.name = name;
    }

    public String getPhoto() {
        return this.photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public Integer getGender() {
        return this.gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return StringUtil.securePhone(phone);
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getBalance() {
        return this.balance;
    }

    public void setBalance(int balance) {
        this.balance = balance;
    }

    public int getPointNum() {
        return this.pointNum;
    }

    public void setPointNum(int pointNum) {
        this.pointNum = pointNum;
    }

    public int getCouponNum() {
        return this.couponNum;
    }

    public void setCouponNum(int couponNum) {
        this.couponNum = couponNum;
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Integer getAge() {
        return this.age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    /**
     * 获取患者性别
     * Patient.getGenderStr()
     *
     * @return
     *
     * @Date 2016年6月21日
     * @since 2.5.0
     */
    @Transient
    public String getGenderStr() {
        if (null == this.gender) {
            return "未知";
        }
        String genderStr;
        switch (this.gender) {
            case Patient.GENDER_FEMALE:
                genderStr = "女";
                break;
            case Patient.GENDER_MALE:
                genderStr = "男";
                break;
            case Patient.GENDER_UNKNOWN:
                genderStr = "未知";
                break;
            default:
                genderStr = "未知";
                break;
        }
        return genderStr;
    }
}
