package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 宣教搜索VO
 * @since 1.0.0
 */
@ApiModel(value = "EduSearchVO", description = "医生宣教搜索VO")
public class EduSearchVO {

    /**
     * 普通搜索
     */
    public static final int KEYWORD_SEARCH_TYPE = 1;

    /**
     * 最常使用搜索
     */
    public static final int COMMON_SEARCH_TYPE = 2;

    /**
     * 最近更新搜索
     */
    public static final int NEWS_SRERCH_TYPE = 3;

    /**
     * 宣教搜索类型
     */
    @ApiModelProperty(value = "搜索类型1关键字搜索2最常使用3最近更新")
    private Integer type;

    /**
     * 宣教标签ID
     */
    @ApiModelProperty(value = "宣教标签ID")
    private Long labelId;

    /**
     * 搜索内容
     */
    @ApiModelProperty(value = "搜索内容")
    private String content;

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Long getLabelId() {
        return labelId;
    }

    public void setLabelId(Long labelId) {
        this.labelId = labelId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

}
