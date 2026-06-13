package com.naiterui.ehp.bs.patient.vo.doctor;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "ConsultCommentVO", description = "评价对象")
public class ConsultCommentVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "患者呢称")
    private String patientNickName;

    @ApiModelProperty(value = "患者头像(有可能为空串)")
    private String patientHeadUrl;

    @ApiModelProperty(value = "评价内容")
    private String commentContent;

    @ApiModelProperty(value = "评价星级")
    private Integer starLevel;

    @ApiModelProperty(value = "评价时间(yyyy-MM-dd hh:mm:ss)")
    private String createdAt;

    public String getPatientNickName() {
        return patientNickName;
    }

    public void setPatientNickName(String patientNickName) {
        this.patientNickName = patientNickName;
    }

    public String getCommentContent() {
        return commentContent;
    }

    public void setCommentContent(String commentContent) {
        this.commentContent = commentContent;
    }

    public Integer getStarLevel() {
        return starLevel;
    }

    public void setStarLevel(Integer starLevel) {
        this.starLevel = starLevel;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getPatientHeadUrl() {
        return patientHeadUrl;
    }

    public void setPatientHeadUrl(String patientHeadUrl) {
        this.patientHeadUrl = patientHeadUrl;
    }

}
