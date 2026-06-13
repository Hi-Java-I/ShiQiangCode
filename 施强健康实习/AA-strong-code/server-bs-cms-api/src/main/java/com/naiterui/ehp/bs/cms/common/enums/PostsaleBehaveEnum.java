package com.naiterui.ehp.bs.cms.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @description: 售后单日志
 * @Author: JiaoYuSheng
 * @Date: 2021-12-07 15:34
 * @program health-mall-postsale
 * {@link PostsaleBehaveEnum}
 */
@Getter
@AllArgsConstructor
public enum PostsaleBehaveEnum {

    UNKNOWN(-1,""),

    ADD_POSTSALE(1,"发起售后单"),

    RECEIPT(2,"确认收货"),

    UPDATE_AMOUNT(3,"修改金额"),

    CANCEL_POSTSALE(4,"取消"),

    REFUND(5,"确认退款")

    ;

    public final Integer code;

    public final String content;

    public static PostsaleBehaveEnum val(Integer gender) {
        // values()方法返回enum实例的数组
        if(gender==null){
            return PostsaleBehaveEnum.UNKNOWN;
        }
        return Arrays.stream(values()).filter(s -> gender.equals(s.getCode())).findFirst().orElse(null);
    }
}
