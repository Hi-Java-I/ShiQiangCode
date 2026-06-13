/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.prescription.sign;



/**
 * 签章主题描述
 * @author Ldl 
 * @since 1.0.0
 */
public class SignatureVO {

    private Double transparent;// 图案透明度
    private Integer width;// 图片宽度
    private Integer height;// 图片高度
    private Double borderWidth;// 边框宽度
    private Double quality;// 图片质量

    public Double getTransparent() {
        return transparent;
    }

    public void setTransparent(Double transparent) {
        this.transparent = transparent;
    }


    public Double getBorderWidth() {
        return borderWidth;
    }

    public void setBorderWidth(Double borderWidth) {
        this.borderWidth = borderWidth;
    }

    public Double getQuality() {
        return quality;
    }

    public void setQuality(Double quality) {
        this.quality = quality;
    }


    @Override
    public String toString() {
        return "SignatureVO [transparent=" + transparent + ", width=" + width + ", height=" + height + ", borderWidth=" + borderWidth + ", quality="
                + quality + "]";
    }

    public Integer getWidth() {
        return width;
    }

    public void setWidth(Integer width) {
        this.width = width;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

}
