package com.naiterui.ehp.bs.doctor.vo.product;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

@ApiModel(value = "ProductImageVO", description = "商品图片")
public class ProductImageVO implements Serializable {

    private static final long serialVersionUID = 5028674496727888644L;

    @ApiModelProperty(value = "大图")
    private String large;

    @ApiModelProperty(value = "小图")
    private String little;


    public String getLarge() {
        return large;
    }

    public void setLarge(String large) {
        this.large = large;
    }

    public String getLittle() {
        return little;
    }

    public void setLittle(String little) {
        this.little = little;
    }

    @Override
    public String toString() {
        return "ProductImageVO{" + "large='" + large + ", little='" + little + '}';
    }
}
