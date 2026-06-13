package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum MedicationRequireApplyStatusEnum {
    DEFAULT(0, "申请已提交，请耐心等待",0),
    ALREADY_RENEWED(1, "医生已开方",1),
    PAUSE(2, "暂停用药",2),
    LOSE_EFFICACY(3, "申请超过7天未处理，已失效",3),
    BD_OTHER_PRESCRIBE(4, "医生另开处方，取消续方申请",4),
    BD_CANCEL_PRESCRIBE(5, "无需续方，取消续方申请",5);

    private final Integer value;
    private final String description;
    private final Integer status;

    MedicationRequireApplyStatusEnum(Integer value, String description, Integer status) {
        this.value = value;
        this.description = description;
        this.status = status;
    }
    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(MedicationRequireApplyStatusEnum.values())
                .filter(x -> Objects.equals(x.getValue(), value))
                .findFirst()
                .map(MedicationRequireApplyStatusEnum::getDescription)
                .orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
    public static Integer getStatusByValue(Integer value) {
        return Arrays.stream(MedicationRequireApplyStatusEnum.values())
                .filter(x -> Objects.equals(x.getValue(), value))
                .findFirst()
                .map(MedicationRequireApplyStatusEnum::getStatus)
                .orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static MedicationRequireApplyStatusEnum getByValue(Integer value) {
        return Arrays.stream(MedicationRequireApplyStatusEnum.values())
                .filter(x -> Objects.equals(x.getValue(), value))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }




}
