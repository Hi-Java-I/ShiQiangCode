package com.drstrong.health.message.tccc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * tccc数据推送回调类型
 *
 * @author lx
 * @date 2023/2/1 13:45
 */
@Getter
@AllArgsConstructor
public enum TcccActionEnum {
    CDR("cdr", "通话记录"),
    RECORD("record", "录音数据");

    private final String code;
    private final String desc;

    public static TcccActionEnum getByCode(String code){
        return Arrays.stream(values())
                .filter(x -> x.code.equals(code))
                .findFirst().orElse(null);
    }
}
