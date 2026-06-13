package com.drstrong.health.common.enums;

import java.util.Arrays;

public enum DrHospitalTypeEnum {

    /**
     * 医院
     */
    HOSPITAL(1, "医院"),

    /**
     * 其他机构
     */
    OTHER_INSTITUTION(2, "其他机构");

    private final Integer code;
    private final String description;

    DrHospitalTypeEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据code获取description
     * @param code 机构类别代码
     * @return 对应的描述信息
     */
    public static String getDescriptionByCode(Integer code) {
        return Arrays.stream(values())
                .filter(type -> type.getCode().equals(code))
                .map(DrHospitalTypeEnum::getDescription)
                .findFirst()
                .orElse("");
    }

    /**
     * 根据code获取枚举对象
     * @param code 机构类别代码
     * @return 对应的枚举对象
     */
    public static DrHospitalTypeEnum getByCode(Integer code) {
        return Arrays.stream(values())
                .filter(type -> type.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
