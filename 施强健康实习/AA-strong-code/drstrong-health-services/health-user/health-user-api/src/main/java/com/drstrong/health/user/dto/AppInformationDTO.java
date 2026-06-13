package com.drstrong.health.user.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/19 19:26
 */
@Data
public class AppInformationDTO implements Serializable {
    private static final long serialVersionUID = -7112070596867694810L;

    private Long id;

    private String appCode;

    private String appName;

    private String appIcon;

    private Integer appSort;

    private Integer appLevel;

    private Integer appType;
}
