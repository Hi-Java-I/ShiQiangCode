package com.drstrong.health.datasync.constants.domain.model;

import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description LabelcategoryInfo
 * @since 2024/6/12
 */
@Data
public class LabelcategoryInfo implements Serializable {

    private Long labelId;

    private Long storeId;

    private String labelName;
    private String icon;

    private Long categoryId;

    private String categoryName;

    private Integer systemFlag;

    private String systemFlagValue;
}
