package com.naiterui.ehp.bs.cms.modules.maintain.emums;

/**
 * 医院性质
 *
 * @author zxr
 */

public enum HospitalTypeEnum {


    UNKNOWN_HOSPITAL("未知类型医院", 0),
    SPECIALIST_HOSPITAL("专科医院", 1),
    GENERAL_HOSPITAL("综合医院", 2);

    private String hospitalTypeName;

    private Integer hospitalType;

    public String getHospitalTypeName() {
        return hospitalTypeName;
    }

    public void setHospitalTypeName(String hospitalTypeName) {
        this.hospitalTypeName = hospitalTypeName;
    }

    public Integer getHospitalType() {
        return hospitalType;
    }

    public void setHospitalType(Integer hospitalType) {
        this.hospitalType = hospitalType;
    }

    HospitalTypeEnum() {
    }

    HospitalTypeEnum(String hospitalTypeName, Integer hospitalType) {
        this.hospitalTypeName = hospitalTypeName;
        this.hospitalType = hospitalType;
    }

    /**
     * 枚举判断医院性质是否为0，1，2
     *
     * @param hospitalType
     * @return
     */
    public static boolean checkHospitalType(Integer hospitalType) {
        HospitalTypeEnum[] values = HospitalTypeEnum.values();
        for (HospitalTypeEnum value : values) {
            if (value.hospitalType.equals(hospitalType)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 枚举基于医院性质名称
     * @param hospitalType
     * @return
     */
    public static String getHospitalTypeName(Integer hospitalType) {
        HospitalTypeEnum[] values = HospitalTypeEnum.values();
        for (HospitalTypeEnum value : values) {
            if(value.hospitalType.equals(hospitalType)){
                return value.getHospitalTypeName();
            }
        }
        return null;
    }
}
