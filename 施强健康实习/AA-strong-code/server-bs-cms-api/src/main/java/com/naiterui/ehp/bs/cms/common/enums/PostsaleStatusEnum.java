package com.naiterui.ehp.bs.cms.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;


@Getter
@AllArgsConstructor
public enum PostsaleStatusEnum {
    /*售后单状态*/
    UNKNOWN(-1,""),
    //待收货未退款(待收货)
    WAIT_RECEIVED_HAVE_NOT_REFUND(0,"待收货未退款"),
    //已收货待退款(待退款)
    WAIT_REFUND_HAVE_RECEIVED(1,"已收货待退款"),
    //已结束(已退款)
    FINISHED(2,"已结束"),
    //已取消
    CANCELLED(3,"已取消"),
    //待收货已退款
    WAIT_RECEIVED_HAVE_REFUND(4,"待收货已退款"),
    //需报损
    HAVE_LOSS(5,"需报损"),
    ;
    public final Integer code;

    public final String content;

    public static PostsaleStatusEnum val(Integer gender) {
        // values()方法返回enum实例的数组
        if(gender==null){
            return PostsaleStatusEnum.UNKNOWN;
        }
        return Arrays.stream(values()).filter(s -> gender.equals(s.getCode())).findFirst().orElse(null);
    }
}
