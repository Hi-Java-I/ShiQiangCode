package com.naiterui.ehp.bs.patient.domain.qrcode;

import static javax.persistence.GenerationType.IDENTITY;

import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 被关注自动回复信息表

 * Date:2018/9/12
 * Time:10:12
 */
@Entity
@Table(name = "patient_attention_reply", schema = "", catalog = "")
public class PatientAttentionReply {

    private Long id;
    private String title;// 标题
    private Integer type;//消息类型（1.文本消息2.图文消息）
    private String content;//内容
    private String linkUrl;//跳转链接
    private String linkCopywriting;//跳转链接文案
    private String converUrl;//封面图片地址
    private String firstTitle;//第一条消息标题
    private String smallCoverUrl;//小封面图片地址
    private String createdBy;
    private Date createdAt;
    private String changedBy;
    private Date changedAt;
    private Integer isDelete;// 删除状态 是否删除（1.否2，是）

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Basic
    @Column(name = "title", nullable = true, length = 64)
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Basic
    @Column(name = "type", nullable = true, length = 2)
    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    @Basic
    @Column(name = "content")
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Basic
    @Column(name = "link_url")
    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    @Basic
    @Column(name = "link_copywriting")
    public String getLinkCopywriting() {
        return linkCopywriting;
    }

    public void setLinkCopywriting(String linkCopywriting) {
        this.linkCopywriting = linkCopywriting;
    }
    @Basic
    @Column(name = "conver_url")
    public String getConverUrl() {
        return converUrl;
    }

    public void setConverUrl(String converUrl) {
        this.converUrl = converUrl;
    }
    @Basic
    @Column(name = "first_title")
    public String getFirstTitle() {
        return firstTitle;
    }

    public void setFirstTitle(String firstTitle) {
        this.firstTitle = firstTitle;
    }
    @Basic
    @Column(name = "small_cover_url")
    public String getSmallCoverUrl() {
        return smallCoverUrl;
    }

    public void setSmallCoverUrl(String smallCoverUrl) {
        this.smallCoverUrl = smallCoverUrl;
    }

    @Basic
    @Column(name = "created_by", nullable = true, length = 32)
    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    @Basic
    @Column(name = "created_at", nullable = true)
    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Basic
    @Column(name = "changed_by", nullable = true, length = 32)
    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    @Basic
    @Column(name = "changed_at", nullable = true)
    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }
    @Basic
    @Column(name = "is_delete")
    public Integer getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Integer isDelete) {
        this.isDelete = isDelete;
    }
}
