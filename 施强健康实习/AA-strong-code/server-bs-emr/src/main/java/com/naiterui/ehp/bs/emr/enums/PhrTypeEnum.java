package com.naiterui.ehp.bs.emr.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 健康档案业务类型文件
 */
@Getter
@AllArgsConstructor
public enum PhrTypeEnum {

    pic(1,"图片");


    private Integer code;
    private String name;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(ChecklistTypeEnum.values()).filter(x -> Objects.equals(value, x.getCode())).findFirst()
                .map(ChecklistTypeEnum::getName).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    }
