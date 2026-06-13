package com.drstrong.health.common.enums.cure;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/11/13 16:25
 * @ClassName: ConsultReservationStatusEnum
 * @Description : 【电话咨询/视频咨询】预约状态枚举
 */
@AllArgsConstructor
@Getter
public enum ConsultReservationStatusEnum {

    /**
     * 【电话咨询/视频咨询】预约状态枚举（服务于医生工作台电话咨询/视频咨询待办）
     */
    ALL(0, "全部"),

    TO_BE_CONFIRMED(1, "待确认"),

    PENDING_CALL(2, "待通话/待视频"),

    PENDING(3, "通话中/视频中"),

    CANCELED(4, "已取消"),

    INVALID(5, "已结束")

    ;


    private final Integer code;

    private final String desc;

    /**
     * 根据code获取枚举
     *
     * @param code
     * @return
     */
    public static ConsultReservationStatusEnum getByCode(Integer code) {
        for (ConsultReservationStatusEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
