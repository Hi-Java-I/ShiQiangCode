package com.drstrong.health.cure.enums;

/**
 * 服务大类枚举
 * @author xialiang
 * @Description
 * @date Created in 15:50 2021/9/9
 */
public enum ServiceTypeEnum {
    CONSULT_SERVICE(1, "CONSULT_SERVICE", "问诊服务"),
    RESERVE_SERVICE(2, "RESERVE_SERVICE", "预约服务"),
    CHECK_SERVICE(3, "CHECK_SERVICE", "检查服务"),
    MEDICAL_SERVICE(4, "MEDICAL_SERVICE", "诊疗服务"),
    GUIDANCE_SERVICE(5, "GUIDANCE_SERVICE", "诊后指导服务"),
    HEALTHY_MANAGEMENT_SERVICE(6, "HEALTHY_MANAGEMENT_SERVICE", "健康管理服务"),
    DEFAULT_SERVICE(0, "DEFAULT_SERVICE", "服务错误");

    private int code;
    private String value;
    private String desc;

    ServiceTypeEnum(int code, String value, String desc) {
        this.code = code;
        this.value = value;
        this.desc = desc;
    }

    public String getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }

    public int getCode() {
        return code;
    }

    public static String getByValue(int code) {
        switch (code) {
            case 1:
                return ServiceTypeEnum.CONSULT_SERVICE.value;
            case 2:
                return ServiceTypeEnum.RESERVE_SERVICE.value;
            case 3:
                return ServiceTypeEnum.CHECK_SERVICE.value;
            case 4:
                return ServiceTypeEnum.MEDICAL_SERVICE.value;
            case 5:
                return ServiceTypeEnum.GUIDANCE_SERVICE.value;
            case 6:
                return ServiceTypeEnum.HEALTHY_MANAGEMENT_SERVICE.value;
            default:
                return ServiceTypeEnum.DEFAULT_SERVICE.value;

        }
    }
}
