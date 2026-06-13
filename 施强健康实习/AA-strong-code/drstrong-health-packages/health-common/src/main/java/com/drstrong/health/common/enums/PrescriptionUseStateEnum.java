package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 处方使用状态
 *
 * @author zhangzhenwu@cnstrong.cn
 * @date 2023/12/18
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum PrescriptionUseStateEnum {

    DEFAULT(-1, "默认"),
    NOT_USED(0, "未使用"),
    USED(1, "使用中"),
    NOT_USED_AUTOMATIC(2, "未使用(自动)"),
    USED_AUTOMATIC(3, "使用中(自动)")
    ;

    private Integer code;

    private String description;

    public static String getDescByCode(Integer code) {
        return Arrays.stream(PrescriptionUseStateEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(PrescriptionUseStateEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }


    public static PrescriptionUseStateEnum getByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static Integer getCodeByAutoCode(Integer code) {
        PrescriptionUseStateEnum stateEnum = Arrays.stream(PrescriptionUseStateEnum.values())
                .filter(x -> Objects.equals(x.getCode(), code))
                .findFirst()
                .orElse(PrescriptionUseStateEnum.DEFAULT);

        // 如果是自动状态，返回对应的手动状态的
        switch (stateEnum) {
            case NOT_USED_AUTOMATIC:
                return PrescriptionUseStateEnum.NOT_USED.getCode();
            case USED_AUTOMATIC:
                return PrescriptionUseStateEnum.USED.getCode();
            default:
                return stateEnum.getCode();  // 其他状态直接返回
        }
    }

    public static Integer getAutoCodeByManualCode(Integer code) {
        PrescriptionUseStateEnum stateEnum = Arrays.stream(PrescriptionUseStateEnum.values())
                .filter(x -> Objects.equals(x.getCode(), code))
                .findFirst()
                .orElse(PrescriptionUseStateEnum.DEFAULT);

        // 如果是手动状态，返回对应的自动状态的描述
        switch (stateEnum) {
            case NOT_USED:
                return PrescriptionUseStateEnum.NOT_USED_AUTOMATIC.getCode();
            case USED:
                return PrescriptionUseStateEnum.USED_AUTOMATIC.getCode();
            default:
                return stateEnum.getCode();  // 其他状态直接返回
        }
    }

}
