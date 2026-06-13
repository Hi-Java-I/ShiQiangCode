package com.naiterui.ehp.bs.emr.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 检查表单
 */
@Getter
@AllArgsConstructor
public enum ChecklistTypeEnum {

    first(1, "前列腺炎相关检查单"),
    second(2, "泌尿系结石相关检查单"),
    third(3, "不育症相关检查单"),
    fourth (4, "女性不孕相关检查单"),
    fifth (5, "月经不调相关检查单"),
    sixth (6, "子宫内膜萎缩（子宫内膜薄）相关检查单"),
    seventh (7, "多囊卵巢综合征相关检查单"),
    eighth (8, "阴道炎相关检查单"),
    ninth (9, "卵巢早衰相关检查单");


    private Integer code;
    private String name;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(ChecklistTypeEnum.values()).filter(x -> Objects.equals(value, x.getCode())).findFirst()
                .map(ChecklistTypeEnum::getName).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }




}
