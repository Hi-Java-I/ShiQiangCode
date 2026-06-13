package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2025/1/2 15:16
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum CureSmsTypeEnum {

    WAIT_SEND(0, "待发送"),
    DELAYED_SEND(1, "免打扰时段取消发送"),
    HAS_BEEN_SENT(2, "已发送"),
    CANCEL_SEND(3, "取消发送"),
    ;

    private Integer code;

    private String name;

    public static String getNameByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(CureSmsTypeEnum::getName).orElse(CharSequenceUtil.EMPTY);
    }

    public static CureSmsTypeEnum getByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst().orElseThrow(() -> new BusinessException("没有找到对应的枚举！"));
    }
}
