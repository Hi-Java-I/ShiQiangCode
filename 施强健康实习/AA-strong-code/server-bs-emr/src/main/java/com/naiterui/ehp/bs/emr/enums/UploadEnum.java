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
public enum UploadEnum {

    NOT_UPLOAD(0, "未上传"),
    NOT_ENTER(1, "未录入"),
    ENTER(2, "已录入");


    private Integer code;
    private String name;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(UploadEnum.values()).filter(x -> Objects.equals(value, x.getCode())).findFirst()
                .map(UploadEnum::getName).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }




}
