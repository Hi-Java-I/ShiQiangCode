package com.drstrong.health.common.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class DictVO implements Serializable {

    private static final long serialVersionUID = 379963436836338904L;

    /**
     * 字典码
     */
    private Integer code;
    /**
     * 字典值
     */
    private String value;
    /**
     * 数量
     */
    private Integer count;

}