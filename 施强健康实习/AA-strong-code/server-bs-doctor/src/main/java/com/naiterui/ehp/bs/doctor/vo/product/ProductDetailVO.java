package com.naiterui.ehp.bs.doctor.vo.product;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;


/**
 * @author fwd
 */
@ApiModel(value = "ProductDetailVO", description = "商品详细信息")
public class ProductDetailVO extends ProductInfoVO implements Serializable {

    private static final long serialVersionUID = -7231026469387753931L;

    /**
     * 简介
     */
    @ApiModelProperty(value = "简介")
    private String introduce;

    /**
     * 商品图片
     */
    @ApiModelProperty(value = "商品图片")
    private List<ProductImageVO> imgs;

    /**
     * 规格参数列表
     */
    @ApiModelProperty(value = "规格参数列表(上)")
    private List<ProductAttrVO> upper;

    /**
     * 规格参数列表
     */
    @ApiModelProperty(value = "规格参数列表(下)")
    private List<ProductAttrVO> lower;

    public List<ProductImageVO> getImgs() {
        return imgs;
    }

    public void setImgs(List<ProductImageVO> imgs) {
        this.imgs = imgs;
    }

    public List<ProductAttrVO> getUpper() {
        return upper;
    }

    public void setUpper(List<ProductAttrVO> upper) {
        this.upper = upper;
    }

    public List<ProductAttrVO> getLower() {
        return lower;
    }

    public void setLower(List<ProductAttrVO> lower) {
        this.lower = lower;
    }

    public String getIntroduce() {
        return introduce;
    }

    public void setIntroduce(String introduce) {
        this.introduce = introduce;
    }
}
