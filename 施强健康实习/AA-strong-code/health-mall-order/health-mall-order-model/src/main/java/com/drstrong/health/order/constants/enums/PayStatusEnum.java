package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Objects;

/**
 * @ClassName: DeliveryTypeEnum
 * @Author:fant
 * @Description: 配送方式枚举类
 * @Date:Create in 13:55 2021/12/6
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum PayStatusEnum implements BaseCode<Integer, String> {

    /**
     * 未支付
     */
    NOT_PAID(0, "未支付"),
    HAVE_PAID(1, "已支付"),
    REFUND_PART(2, "商品部分退款"),
    REFUND_ALL(3, "全部退款"),
    REFUND_ALL_PART(4, "商品已全部退款,运费未退完"),
    ;
    private Integer code;

    private String name;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(PayStatusEnum.values()).filter(x -> Objects.equals(value, x.getCode())).findFirst()
                .map(PayStatusEnum::getName).orElse(StringUtils.EMPTY);
    }

}
