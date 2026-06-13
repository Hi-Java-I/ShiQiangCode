package com.naiterui.ehp.bs.emr.vo;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "SaveCaseVO", description = "保存病历返回VO")
public class SaveCaseVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "true:需要反写本地备注,false不需要")
    @JsonInclude(Include.NON_NULL)
    private Boolean remarkFlag;

    @ApiModelProperty(value = "病历id")
    @JsonInclude(Include.NON_NULL)
    private String recordId;

    @ApiModelProperty(value = "会话id")
    @JsonInclude(Include.NON_NULL)
    private String sessionId;

    @ApiModelProperty(value = "消息ID")
    @JsonInclude(Include.NON_NULL)
    private String messageId;

    @ApiModelProperty(value = "发送时间(毫秒)")
    @JsonInclude(Include.NON_NULL)
    private Long sendTime;

    @ApiModelProperty(value = "会话开启时间(毫秒)")
    @JsonInclude(Include.NON_NULL)
    private Long beginTime;

    @ApiModelProperty(value = "是否经过开启新会话")
    @JsonInclude(Include.NON_NULL)
    private Boolean newSessionFlag;

    @ApiModelProperty(value = "是否是付费会话，0:免费，1付费")
    @JsonInclude(Include.NON_NULL)
    private Integer consultPayType;

    @ApiModelProperty(value = "会话发起类型，0-普通免费会话，1-患者发起普通付费咨询，2-线上诊室找医生会话 ")
    @JsonInclude(Include.NON_NULL)
    private Integer consultSourceType;

    public Boolean getRemarkFlag() {
        return remarkFlag;
    }

    public void setRemarkFlag(Boolean remarkFlag) {
        this.remarkFlag = remarkFlag;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public Long getSendTime() {
        return sendTime;
    }

    public void setSendTime(Long sendTime) {
        this.sendTime = sendTime;
    }

    public Long getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(Long beginTime) {
        this.beginTime = beginTime;
    }

    public Boolean getNewSessionFlag() {
        return newSessionFlag;
    }

    public void setNewSessionFlag(Boolean newSessionFlag) {
        this.newSessionFlag = newSessionFlag;
    }

    public Integer getConsultPayType() {
        return consultPayType;
    }

    public void setConsultPayType(Integer consultPayType) {
        this.consultPayType = consultPayType;
    }

    public Integer getConsultSourceType() {
        return consultSourceType;
    }

    public void setConsultSourceType(Integer consultSourceType) {
        this.consultSourceType = consultSourceType;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
