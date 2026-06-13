package com.drstrong.health.message.tccc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * tccc， 手机接听模式 0 - 关闭 | 1 - 仅离线 | 2 - 始终
 * 参考资料：https://cloud.tencent.com/document/product/679/76322
 *
 * @author lx
 * @date 2023/2/13 10:45
 */
@Getter
@AllArgsConstructor
public enum TcccUseMobileAcceptEnum {
    OFF(0, "关闭"),
    ONLY_OFFLINE(1, "仅离线"),
    ALWAYS(2, "始终");

    private final Integer value;
    private final String name;

    public static String getNameByValue(Integer value){
        return Arrays.stream(values())
                .filter(x -> x.value.equals(value))
                .map(TcccUseMobileAcceptEnum::getName)
                .findFirst().orElse(null);
    }
}
