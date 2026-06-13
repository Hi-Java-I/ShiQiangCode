package com.naiterui.ehp.bs.recommend.enums;

import java.util.Arrays;
import java.util.Objects;

/**
 * 结算状态
 */
public enum PresAccountStatusEnum {
    WAIT_ASSERT(0, "待判定", "待结算"),
    WAIT_SETTLEMENT(1, "待结算", "待结算"),
    NOT_SETTLEMENT(2, "不结算", "不结算"),
    ONLINE_SETTLEMENT(3, "线上结算", "确认结算"),
    OFFLINE_SETTLEMENT(4, "线下结算", "确认结算");
    private Integer code;
    private String value;
    private String display;

    PresAccountStatusEnum(Integer code, String value, String display) {
        this.code = code;
        this.value = value;
        this.display = display;
    }

    public String getValue() {
        return this.value;
    }

    public Integer getCode() {
        return code;
    }

    public String getDisplay() {
        return this.display;
    }

    public static PresAccountStatusEnum getPresAccountStatusEnum(int value) {
        for (PresAccountStatusEnum presAccountStatusEnum : PresAccountStatusEnum.values()) {
            if (value == presAccountStatusEnum.getCode()) {
                return presAccountStatusEnum;
            }
        }
        return null;
    }

    public static String getDisplayByCode(Integer code) {
        return Arrays.stream(PresAccountStatusEnum.values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(PresAccountStatusEnum::getDisplay).orElse("");
    }
}
