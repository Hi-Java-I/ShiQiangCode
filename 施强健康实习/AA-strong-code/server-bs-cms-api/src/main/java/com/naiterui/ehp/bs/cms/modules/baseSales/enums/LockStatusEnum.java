package com.naiterui.ehp.bs.cms.modules.baseSales.enums;

import com.naiterui.ehp.bs.cms.common.constants.RecomStatusEnum;
import lombok.Getter;

import java.util.Objects;

/**
 * @author liping
 * @since 2023/2/13
 */
@Getter
public enum LockStatusEnum {

    HISTORY_DATA(1, "快照"),
    NOW_DATA(2, "即时"),
    NO_DATA(3, "无数据");

    private final Integer code;
    private final String name;

    LockStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

}
