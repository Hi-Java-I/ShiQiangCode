package com.drstrong.health.third.party.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * @author huangpeng
 * @description LeotaoAppTypeEnum
 * @since 2024/5/6
 */
@Getter
@AllArgsConstructor
public enum LeotaoAppTypeEnum {

    BD_WOKE_BENCH(1, "BD工作台"),
    SHI_QIANG_HEALTH(2, "施强健康");

    private final Integer code;
    private final String value;


    public static LeotaoAppTypeEnum getEnumByCode(Integer code) {
        return Stream.of(LeotaoAppTypeEnum.values())
                .filter(leotaoAppTypeEnum -> Objects.equals(leotaoAppTypeEnum.getCode(), code))
                .findFirst().orElse(null);
    }

}
