package com.naiterui.ehp.bs.cms.common.enums;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum QyWeixinUserEnum implements BaseCode<String, String> {

    ALL("@all", "所有人")

    ;

    private final String code;

    private final String name;
}
