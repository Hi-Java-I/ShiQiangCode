package com.drstrong.health.common.enums;

import lombok.Getter;

/**
 * 符号枚举
 *
 * @author zws
 */
@Getter
public enum SymbolEnum {

    /**
     * 分割;
     */
    SEMICOLON(0, ";"),
    /**
     * 破折号-
     * 用于姓名类型与姓名连接
     */
    DASH(1, "-"),
    /**
     * 逗号
     * */
    COMMA(2,","),
    /**
     * 中文  左中括号
     * */
    CHINESE_SQUARE_BRACKETS_LEFT(3,"【"),
    /**
     * 中文 右中括号
     * */
    CHINESE_SQUARE_BRACKETS_RIGHT(4,"】"),
    /**
     * 点
     * */
    DOT(5,"."),
    /**
     * 顿号
     * */
    PAUSE(6,"、"),
    /**
     * path
     * */
    PATH(7,"://"),
    /**
     * https
     * */
    HTTPS(8,"https"),
    /**
     * 星号
     * */
    ASTERISK(9,"*"),
    ;
    private final Integer code;
    private final String symbol;

    SymbolEnum(Integer code, String symbol) {
        this.code = code;
        this.symbol = symbol;
    }
}
