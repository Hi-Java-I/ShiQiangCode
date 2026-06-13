package com.drstrong.health.message.tccc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.Arrays;

/**
 * @author aliangstory
 */
@Getter
@AllArgsConstructor
public enum TcccOperateTypeEnum {

    /**
     * 注册坐席
     */
    REGISTER_SEAT(1,"注册虚拟坐席"),

    /**
     * 删除虚拟坐席
     */
    DELETE_SEAT(2,"删除虚拟坐席"),

    /**
     * 虚拟坐席换绑手机号
     */
    CHANGE_MOBILE(3,"换绑手机号");

    private final Integer code;
    private final String desc;

    public static TcccOperateTypeEnum getByCode(Integer code){
        return Arrays.stream(values())
                .filter(x -> x.code.equals(code))
                .findFirst().orElse(null);
    }
}
