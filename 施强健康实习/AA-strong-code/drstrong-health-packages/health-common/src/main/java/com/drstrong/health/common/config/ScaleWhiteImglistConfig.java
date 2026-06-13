package com.drstrong.health.common.config;

import lombok.Data;

import java.util.List;

@Data
public class ScaleWhiteImglistConfig {

    /**
     * 枚举类型的1表示开始测评，2表示阅读全文
     */
    private Integer type;

    private String img;
}
