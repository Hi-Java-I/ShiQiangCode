package com.drstrong.health.im.domain.message;

import lombok.Data;

import java.io.Serializable;

/**
 * @description: 文件尺寸
 * @author: xushaohua
 * @date: 2021-8-23
 */
@Data
public class Size implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 高度
     */
    private String height;

    /**
     * 宽度
     */
    private String width;
}
