package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum MedicationRequireApplySubStatusEnum {

    EXPIRED(-1, "续方申请过期", -1),
    MANUAL_WAIT(0, "手动续方待处理", 0),
    AUTO_SUCCESS(1, "自动续方成功", 1),
    AUTO_FAIL_STOCK_NOT_ENOUGH(2, "自动续方失败-库存不足", 2),
    MANUAL_SUCCESS(3, "医生手动续方成功", 3),
    COMMUNICATING(4, "医患正在沟通", 4),
    PAUSE(5, "暂停用药", 5),
    COMMUNICATING_FINISH(6, "医生沟通完手动完成待办(已开方)", 6),
    BD_OTHER_PRESCRIBE(7, "BD点击医生另开处方，取消该续方申请", 7),
    BD_CANCEL_PRESCRIBE(8, "BD点击无需续方，取消该续方申请", 8);


    private final Integer value;
    private final String description;
    private final Integer status;

    MedicationRequireApplySubStatusEnum(Integer value, String description, Integer status) {
        this.value = value;
        this.description = description;
        this.status = status;
    }

    public static String getDescriptionByValue(Integer value) {
        for (MedicationRequireApplySubStatusEnum item : values()) {
            if (item.value.equals(value)) {
                return item.description;
            }
        }
        return null;
    }

    public static Integer getStatusByValue(Integer value) {
        for (MedicationRequireApplySubStatusEnum item : values()) {
            if (item.value.equals(value)) {
                return item.status;
            }
        }
        return null;
    }

    public static MedicationRequireApplySubStatusEnum getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (MedicationRequireApplySubStatusEnum status : values()) {
            if (Objects.equals(status.getValue(), value)) {
                return status;
            }
        }
        return null;
    }

    public static MedicationRequireApplySubStatusEnum byValue(Integer value) {
        return Arrays.stream(MedicationRequireApplySubStatusEnum.values())
                .filter(x -> Objects.equals(x.getValue(), value))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

}
