/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.prescription.sign;



/**
 * 签章文字描述
 * @author Ldl 
 * @since 1.0.0
 */
public class SignatureTextVO {

    private String text;// 文字
    private String gravity;// 布局位置
    private Integer fontSize;// 字体大小
    private Double coordinateX;// 起始横坐标
    private Double coordinateY;// 起始纵坐标
    private Double transparent;// 透明度
    private String fontType;// 字体样式
    private String fontColor;// 字体颜色

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getGravity() {
        return gravity;
    }

    public void setGravity(String gravity) {
        this.gravity = gravity;
    }

    public Double getCoordinateX() {
        return coordinateX;
    }

    public void setCoordinateX(Double coordinateX) {
        this.coordinateX = coordinateX;
    }

    public Double getCoordinateY() {
        return coordinateY;
    }

    public void setCoordinateY(Double coordinateY) {
        this.coordinateY = coordinateY;
    }

    public Double getTransparent() {
        return transparent;
    }

    public void setTransparent(Double transparent) {
        this.transparent = transparent;
    }

    public String getFontType() {
        return fontType;
    }

    public void setFontType(String fontType) {
        this.fontType = fontType;
    }

    public Integer getFontSize() {
        return fontSize;
    }

    public void setFontSize(Integer fontSize) {
        this.fontSize = fontSize;
    }

    public String getFontColor() {
        return fontColor;
    }

    public void setFontColor(String fontColor) {
        this.fontColor = fontColor;
    }


    @Override
    public String toString() {
        return "SignatureTextVO [text=" + text + ", gravity=" + gravity + ", fontSize=" + fontSize + ", coordinateX=" + coordinateX + ", coordinateY="
                + coordinateY + ", transparent=" + transparent + ", fontType=" + fontType + ", fontColor=" + fontColor + "]";
    }

}
