package com.naiterui.ehp.bs.emr.enums;

import cn.hutool.core.util.CharUtil;
import org.springframework.boot.actuate.endpoint.invoke.convert.ConversionServiceParameterValueMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lx
 * @date 2022/4/20 15:05
 */
public enum AllergyEnum {
    EMPTY(0, "无"),
    PENICILLIN(1, "青霉素"),
    CEPHALOSPORIN(2, "头孢类抗生素"),
    TETANUS(3, "破伤风抗霉素"),
    PROCAINE(4,"普鲁卡因"),
    DICAINE(5,"地卡因"),
    SULFONAMIDES(6,"磺胺类药物"),
    VITAMIN_B1(7,"维生素b1"),
    UROGRAFIN(8,"泛影葡胺"),
    ASPIRIN(9,"阿司匹林"),
    MANGO(10,"芒果"),
    MILK(11,"牛奶"),
    SEAFOOD(12,"海鲜"),
    BAMBOO_SHOOT(13,"笋"),
    MUSHROOM(14,"香菇"),
    CUCUMBER(15,"黄瓜"),
    POLLEN(16,"花粉"),
    OIL_PAINT(17,"油漆"),
    COAT(18,"毛皮"),
    COSMETICS(19,"化妆品");

    private Integer value;
    private String desc;

    AllergyEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static AllergyEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElse(null);
    }

    public Integer getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }

    public static List<String> getAllAllergyDesc() {
        return Stream.of(values()).map(AllergyEnum::getDesc).collect(Collectors.toList());
    }

    public static String getAllAllergyDescString() {
        return Stream.of(values()).map(AllergyEnum::getDesc).collect(Collectors.joining(","));
    }

}
