package com.drstrong.health.cure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LeTaoMessageLinkTypeEnum {
    /**
     * 忽略(默认)
     */
    DEFAULT("0", "默认"),
    /**
     * web端
     */
    WEB("1", "web"),
    /**
     * h5
     */
    H5("2", "h5"),
    /**
     * pad
     */
    PAD("3", "pad"),
    /**
     * app
     */
    APP("4", "app");

    private final String code;
    private final String name;
}
