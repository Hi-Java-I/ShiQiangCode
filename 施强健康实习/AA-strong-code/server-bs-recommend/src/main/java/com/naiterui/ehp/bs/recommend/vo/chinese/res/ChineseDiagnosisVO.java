package com.naiterui.ehp.bs.recommend.vo.chinese.res;


import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;

/**
 * 诊断搜索返回值
 */
public class ChineseDiagnosisVO implements Serializable {

    private static final long serialVersionUID = 2176682205724115519L;
    private Long id;
    private String name;
    private String mainCode;
    private String attachCode;
    private Integer type;
    private Float score;
    private Integer weightCustom;
    private Integer weightDef;

    public ChineseDiagnosisVO() {

    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMainCode() {
        return mainCode;
    }

    public void setMainCode(String mainCode) {
        this.mainCode = mainCode;
    }

    public String getAttachCode() {
        return attachCode;
    }

    public void setAttachCode(String attachCode) {
        this.attachCode = attachCode;
    }

    public Integer getType() {
        return this.type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Float getScore() {
        return score;
    }

    public void setScore(Float score) {
        this.score = score;
    }

    public Integer getWeightCustom() {
        return weightCustom;
    }

    public void setWeightCustom(Integer weightCustom) {
        this.weightCustom = weightCustom;
    }

    public Integer getWeightDef() {
        return weightDef;
    }

    public void setWeightDef(Integer weightDef) {
        this.weightDef = weightDef;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

}
