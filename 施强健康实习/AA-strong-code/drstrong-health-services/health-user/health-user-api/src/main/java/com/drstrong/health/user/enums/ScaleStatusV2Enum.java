package com.drstrong.health.user.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 最新的量表填写枚举,增加了填写中的状态
 * <p/> 数据库表中目前仅有 0 和 1,原有的 0 表示未填写,1 表示已填写
 *      为了不影响之前的数据,所以新建了一个枚举,后面如果有要区分三种状态的,使用该枚举类
 *
 * @author liuqiuyi
 * @date 2025/4/24 17:32
 */
@Getter
public enum ScaleStatusV2Enum {
    /**
     *
     */
    NOT_FILLED(-1, "未填写"),
    WRITE_IN(0, "填写中"),
    WRITE_FINISH(1, "已完成");

    private Integer value;
    private String description;

    ScaleStatusV2Enum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static ScaleStatusV2Enum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }


}
