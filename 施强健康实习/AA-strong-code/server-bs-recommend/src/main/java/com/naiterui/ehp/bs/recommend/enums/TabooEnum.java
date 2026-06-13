/**
 *
 */
package com.naiterui.ehp.bs.recommend.enums;


/**
 * 中药服用禁忌
 */
public enum TabooEnum {
    A("无"),
    B("忌油腻"),
    C("忌辛辣"),
    D("忌生冷"),
    E("忌烟酒"),
    F("忌发物"),
    G("忌荤腥"),
    H("忌刺激性物"),
    I("忌光敏食物"),
    J("忌难消化食物"),
    K("备孕禁服"),
    L("怀孕禁服"),
    M("哺乳禁服"),
    N("经期停服"),
    O("感冒停服"),
    P("忌与西药同服"),
    Q("忌甜食"),
    ;
    private String value;

    TabooEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

}
