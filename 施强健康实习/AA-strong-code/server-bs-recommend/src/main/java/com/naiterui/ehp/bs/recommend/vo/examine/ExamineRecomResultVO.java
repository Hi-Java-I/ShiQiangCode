package com.naiterui.ehp.bs.recommend.vo.examine;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 检查单推荐结果信息
 * @author mudou
 * @since 2.12.0
 */
@ApiModel(value = "检查单推荐结果信息", description = "检查单推荐结果信息")
public class ExamineRecomResultVO {

    /** 检查申请单ID */
    @ApiModelProperty(value = "推荐ID", example = "1")
    private Long recomId;

    /** 是否更新备注名 */
    @ApiModelProperty(value = "是否更新备注名", example = "false")
    private Boolean changedRemarkName;

    /** 会话ID */
    @ApiModelProperty(value = "会话ID", example = "7962_38_1452862632496")
    private String sessionId;

    /** 消息ID */
    @ApiModelProperty(value = "消息ID", example = "48ldhf83jhkaft7qqadk")
    private String messageId;

    @ApiModelProperty(value = "发送时间(毫秒)", example = "1302238374929")
    private Long sendTime;

    @ApiModelProperty(value = "会话开启时间(毫秒)", example = "1302238374929")
    private Long beginTime;
    @ApiModelProperty(value = "是否是付费会话，0:免费，1付费")
    @JsonInclude(Include.NON_NULL)
    private Integer consultPayType;

    @ApiModelProperty(value = "会话发起类型，0-普通免费会话，1-患者发起普通付费咨询，2-线上诊室找医生会话 ")
    @JsonInclude(Include.NON_NULL)
    private Integer consultSourceType;

    public ExamineRecomResultVO() {
        super();
    }

    public ExamineRecomResultVO(Long recomId, Boolean changedRemarkName, String sessionId, String messageId, Long sendTime, Long beginTime,
            Integer consultPayType, Integer consultSourceType) {
        super();
        this.recomId = recomId;
        this.changedRemarkName = changedRemarkName;
        this.sessionId = sessionId;
        this.messageId = messageId;
        this.sendTime = sendTime;
        this.beginTime = beginTime;
        this.consultPayType = consultPayType;
        this.consultSourceType = consultSourceType;
    }

    public Long getRecomId() {
        return recomId;
    }

    public void setRecomId(Long recomId) {
        this.recomId = recomId;
    }

    public Boolean getChangedRemarkName() {
        return changedRemarkName;
    }

    public void setChangedRemarkName(Boolean changedRemarkName) {
        this.changedRemarkName = changedRemarkName;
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

}
