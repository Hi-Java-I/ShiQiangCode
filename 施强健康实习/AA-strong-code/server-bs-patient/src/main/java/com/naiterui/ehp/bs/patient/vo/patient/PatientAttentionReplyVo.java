package com.naiterui.ehp.bs.patient.vo.patient;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 关注回复vo

 * Date:2018/9/12
 * Time:16:59
 */
public class PatientAttentionReplyVo implements Serializable {

    private static final long serialVersionUID = 651877255572207848L;
    private Long id;
    private String title;// 标题
    private Integer type;//消息类型（1.文本消息2.图文消息）
    private String content;//内容
    private String linkUrl;//跳转链接
    private String linkCopywriting;//跳转链接文案
    private String converUrl;//封面图片地址
    private String firstTitle;//第一条消息标题
    private String smallCoverUrl;//小封面图片地址
    @JsonIgnore
    private String createdBy;
    @JsonIgnore
    private Date createdAt;
    @JsonIgnore
    private String changedBy;
    @JsonIgnore
    private Date changedAt;
    @JsonIgnore
    private Integer isDelete;// 删除状态 是否删除（1.否2，是）

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public String getLinkCopywriting() {
        return linkCopywriting;
    }

    public void setLinkCopywriting(String linkCopywriting) {
        this.linkCopywriting = linkCopywriting;
    }

    public String getConverUrl() {
        return converUrl;
    }

    public void setConverUrl(String converUrl) {
        this.converUrl = converUrl;
    }

    public String getFirstTitle() {
        return firstTitle;
    }

    public void setFirstTitle(String firstTitle) {
        this.firstTitle = firstTitle;
    }

    public String getSmallCoverUrl() {
        return smallCoverUrl;
    }

    public void setSmallCoverUrl(String smallCoverUrl) {
        this.smallCoverUrl = smallCoverUrl;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    public Integer getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Integer isDelete) {
        this.isDelete = isDelete;
    }
}
