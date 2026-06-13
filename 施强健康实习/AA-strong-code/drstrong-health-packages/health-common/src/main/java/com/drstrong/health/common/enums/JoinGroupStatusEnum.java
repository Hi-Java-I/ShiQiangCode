package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.google.common.collect.Lists;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 入组状态
 * @author admin
 */
@Getter
public enum JoinGroupStatusEnum {

    UNDECIDED(0, "未判定"),
    JOIN_GROUP (1, "入组药品"),
    NO_JOIN_GROUP (2, "非入组药品"),
    ;

    private Integer code;
    private String msg;

    JoinGroupStatusEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }


}
