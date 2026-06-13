package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;


@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum MsgShowTypeEnum {

    PRE_WAIT_AUDIT(1, "处方待审核消息展示"),
    ;

    private Integer code;

    private String desc;

}
