package com.naiterui.ehp.bs.patient.vo.doctor;

import java.io.Serializable;

/**
 * 明星医生信息
 * @author YongYang
 * @since 1.0.0
 */
public class StarInfoVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -304576991854154237L;

    private String name;

    private String title;

    private String backgroundImg;

    private String departmentName;

    private String fuzzyImg;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBackgroundImg() {
        return this.backgroundImg;
    }

    public void setBackgroundImg(String backgroundImg) {
        this.backgroundImg = backgroundImg;
    }

    public String getDepartmentName() {
        return this.departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getFuzzyImg() {
        return this.fuzzyImg;
    }

    public void setFuzzyImg(String fuzzyImg) {
        this.fuzzyImg = fuzzyImg;
    }

    @Override
    public String toString() {
        return "StarInfoVO{" + "name='" + this.name + '\'' + ", title='" + this.title + '\'' + ", backgroundImg='" + this.backgroundImg + '\''
                + ", departmentName='" + this.departmentName + '\'' + ", fuzzyImg='" + this.fuzzyImg + '\'' + '}';
    }
}
