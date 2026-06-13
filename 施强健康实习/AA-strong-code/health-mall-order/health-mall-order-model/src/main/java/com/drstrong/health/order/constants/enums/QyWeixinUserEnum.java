package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Mars
 * @since 2021/6/15 14:17.
 */
@Getter
@AllArgsConstructor
public enum QyWeixinUserEnum implements BaseCode<String, String> {
    /**
     * 所有人
     */
    ALL("@all", "所有人"),
    FANT("15355474436","范腾"),
    MARS("18676725068","张志煋"),
    LQY("18871476175", "刘秋意"),
    ;

    private String code;
    private String name;
}
