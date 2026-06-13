package com.naiterui.ehp.bs.doctor.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum PatientSessionStatusEnum {
    STILL_CONCERNED(1, "有环信群聊仍然关注"),
    CANCEL_ATTENTION(2, "有环信群聊取消关注公众号"),
    CANCEL_ATTENTION_AND_NO_GROUP_CHAT(3, "无环信群聊且取消关注公众号");

    private final Integer value;
    private final String description;

    PatientSessionStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static PatientSessionStatusEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}
