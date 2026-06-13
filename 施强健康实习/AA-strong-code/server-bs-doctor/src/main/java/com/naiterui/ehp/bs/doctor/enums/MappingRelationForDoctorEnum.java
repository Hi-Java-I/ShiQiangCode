package com.naiterui.ehp.bs.doctor.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 字段映射关系
 * @author gujiadi@cnstrong.cn
 * @date 2022/12/21
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum MappingRelationForDoctorEnum {

    //基本信息
    DEPARTMENT_ID("departmentId", "科室"),
    TITLE_ID("titleId", "职称"),
    HOSPITAL_ID("hospitalId", "医院"),
    CITY_ID("cityId", "城市"),
    EXPERTISE("expertise", "擅长"),
    INTRODUCTION("introduction", "简介"),

    //执照信息
    AVATAR("avatar", "头像"),
    EM_CARD("emcard", "我的工作证"),
    MEDICAL_LICENSE_URL("medicalLicenseUrl", "医生执业证书"),
    MEDICAL_LICENSE("medicalLicense", "证书编号"),
    URLS("urls", "图片"),
    NUMBER("number", "编号"),
    QUA_NUMBER("quaNumber", "资格证编号"),
    ;

    private String code;

    private String value;

    public static String getValueByCode(String code) {
        return Arrays.stream(MappingRelationForDoctorEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(MappingRelationForDoctorEnum::getValue).orElse(CharSequenceUtil.EMPTY);
    }

    public static List<String> getCodes() {
        return Arrays.stream(MappingRelationForDoctorEnum.values()).map(MappingRelationForDoctorEnum::getCode).collect(Collectors.toList());
    }

}
