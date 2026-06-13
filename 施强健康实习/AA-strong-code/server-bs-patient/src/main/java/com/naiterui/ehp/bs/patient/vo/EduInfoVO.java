package com.naiterui.ehp.bs.patient.vo;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 宣教VO

 * @version 2017年4月5日 by wangchuan
 */
@ApiModel(value = "EduInfoVO", description = "宣教vo")
public class EduInfoVO implements Serializable {

    private static final long serialVersionUID = -9125881904685696106L;

    /**
     * 宣教id
     */
    @ApiModelProperty(value = "宣教id")
    private Long eduId;

    /**
     * 宣教标题
     */
    @ApiModelProperty(value = "宣教标题")
    private String eduTitle;
    /**
     * 宣教来源
     */
    @ApiModelProperty(value = "宣教来源")
    private String eduOrigin;

    /**
     * 宣教URL
     */
    @ApiModelProperty(value = "宣教URL")
    private String eduUrl;

    public Long getEduId() {
        return this.eduId;
    }

    public void setEduId(Long eduId) {
        this.eduId = eduId;
    }

    public String getEduTitle() {
        return this.eduTitle;
    }

    public void setEduTitle(String eduTitle) {
        this.eduTitle = eduTitle;
    }

    public String getEduOrigin() {
        return this.eduOrigin;
    }

    public void setEduOrigin(String eduOrigin) {
        this.eduOrigin = eduOrigin;
    }

    public String getEduUrl() {
        return this.eduUrl;
    }

    public void setEduUrl(String eduUrl) {
        this.eduUrl = eduUrl;
    }

    @Override
    public String toString() {
        return "EduInfoVO{" + "eduId=" + this.eduId + ", eduTitle='" + this.eduTitle + '\'' + ", eduOrigin='" + this.eduOrigin + '\'' + ", eduUrl='"
                + this.eduUrl + '\'' + '}';
    }
}
