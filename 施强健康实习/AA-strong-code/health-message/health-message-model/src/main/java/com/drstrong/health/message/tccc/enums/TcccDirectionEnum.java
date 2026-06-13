package com.drstrong.health.message.tccc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * tccc通话方向（以客服的角度）
 *
 * @author lx
 * @date 2023/2/1 13:45
 */
@Getter
@AllArgsConstructor
public enum TcccDirectionEnum {
    /**
     * 呼入（患者回拨）
     */
    CALL_IN(0, "呼入"),
    /**
     * 呼出（客服主动拨打患者电话）
     */
    CALL_OUT(1, "呼出");

    private final Integer value;
    private final String desc;

    public static TcccDirectionEnum getByValue(Integer value) {
        return Arrays.stream(values())
                .filter(x -> x.value.equals(value))
                .findFirst().orElse(null);
    }

    public static boolean isCallIn(Integer value) {
        return Objects.equals(CALL_IN.value, value);
    }
}
