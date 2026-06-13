package com.drstrong.health.common.enums;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PrescriptionEffectivenessSourceEnum {

    /**
     * 1-系统续方 2-系统非续方 3-BD工单 4-BD其他  5-健管工单 6-健管其他
     */
    SYSTEM_REQUIRED(1, "系统-续方"),
    SYSTEM_NOT_REQUIRED(2, "系统-非续方"),
    BD_WORK_ORDER(3, "人工-BD工单"),
    BD_OTHER(4, "人工-BD其他"),
    DA_WORK_ORDER(5, "人工-健管工单"),
    DA_OTHER(6, "人工-健管其他"),
    PATIENT(7, "患者");

    private final Integer value;
    private final String description;


    PrescriptionEffectivenessSourceEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static PrescriptionEffectivenessSourceEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public Integer getValue() {
        return this.value;
    }
}
