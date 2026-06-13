package com.drstrong.health.user.constants;


/**
 * @author: zkp
 * @date: 2021/8/30
 */
public class PatientConstant {

    /**
     * 认证状态-未认证
     */
    public static final int REAL_STATUS_UNAUDIT = 0;

    /**
     * 认证状态-已认证
     */
    public static final int REAL_STATUS_SUCCESS = 1;

    /**
     * 女：<code>GENDER_FEMALE</code>
     */
    public static final int GENDER_FEMALE = 0;
    /**
     * 男：<code>GENDER_MALE</code>
     */
    public static final int GENDER_MALE = 1;
    /**
     * 未知：<code>GENDER_UNKNOWN</code>
     */
    public static final int GENDER_UNKNOWN = 2;

    //男
    public static final String GENDER_MALE_M = "M";
    //女
    public static final String GENDER_FEMALE_F = "F";

    /**
     * UcPatientAccountTypeInfoEntity.accountType 字段 0微信
     */
    public static final Integer PATIENT_ACCOUNT_TYPE_WECHAT = 0;

    /**
     * UcPatientAccountTypeInfoEntity.accountType 字段 1支付宝
     */
    public static final Integer PATIENT_ACCOUNT_TYPE_ALIPAY = 1;


    public static final String REDIS_PRE_PT = "USER:REALAUTH:";

    /**
     * <验证码频率，60秒>
     */
    public static final int SMS_FREQUENCY = 60;

    /**
     * 默认收货地址
     */
    public static final Integer DEFAULT_ADDR = 1;

    public static Integer getUcGender(Integer patientGender){
        if (patientGender.equals(GENDER_FEMALE)){
            return UcUserConstant.GENDER_FEMALE;
        }else if (patientGender.equals(GENDER_MALE)){
            return UcUserConstant.GENDER_MALE;
        }else {
            return UcUserConstant.GENDER_UNKNOWN;
        }
    }


}
