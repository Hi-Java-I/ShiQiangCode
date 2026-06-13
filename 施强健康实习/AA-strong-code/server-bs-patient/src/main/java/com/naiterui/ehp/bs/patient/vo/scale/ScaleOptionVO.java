package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 量表选项VO
 */
@ApiModel(value = "ScaleOptionVO", description = "量表选项")
public class ScaleOptionVO implements Serializable {

    /**
     * serialVersionUID
     */
    private static final long serialVersionUID = -2399822505956874354L;
    /**
     * 选项文案
     */
    @ApiModelProperty(value = "选项文案")
    private String option;
    /**
     * 选项索引
     */
    @ApiModelProperty(value = "选项索引")
    private int index;
    /**
     * 选项分
     */
    @ApiModelProperty(value = "选项分")
    private int point;
    /**
     * 选项图片
     */
    @ApiModelProperty(value = "选项图片")
    private String icon;

    public String getOption() {
        return this.option;
    }

    public void setOption(String option) {
        this.option = option;
    }

    public int getIndex() {
        return this.index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int getPoint() {
        return this.point;
    }

    public void setPoint(int point) {
        this.point = point;
    }

    public String getIcon() {
        return this.icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}
