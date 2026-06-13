package com.naiterui.ehp.bs.emr.vo;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "RecordRecomExplainVO", description = "病历处方说明VO")
public class RecordRecomExplainVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "说明文字")
    private String text;

    @ApiModelProperty(value = "图片")
    private String imgUrl;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
