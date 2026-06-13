package com.naiterui.ehp.bs.patient.domain.qrcode;

import static javax.persistence.GenerationType.IDENTITY;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

import com.google.common.base.MoreObjects;

/**
 * 医生场景二维码策略
 *

 * @since 2.7.1
 */
@Entity
@Table(name = "doctor_custom_qrcode_strategy_detail")
public class DoctorCustomQrcodeStrategyDetail implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 845084827072132890L;

    private Long id; // 主键
    private Long strategyId;      //二维码策略id
    private Integer count; // 发送次数
    private String sendTime;//发送时间(固定周期的为定时表达式，非固定周期的为发送时间的秒数)
    private Integer type;//消息类型（1.文本消息2.图文消息）
    private String title;//标题
    private String content;//内容
    private String linkUrl;//跳转链接
    private String linkCopywriting;//跳转链接文案
    private String converUrl;//封面图片地址
    private String firstTitle;//第一条消息标题
    private String smallCoverUrl;//小封面图片地址
    private Boolean available;  //是否有效(0:否,1:是)
    private Date createdAt; // 创建时间
    private String createdBy; // 创建人
    private String changedBy; // 修改人
    private Date changedAt; // 修改时间


    @Id
    @Column(name = "id", unique = true, nullable = false)
    @GeneratedValue(strategy = IDENTITY)
    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Column(name = "strategy_id")
    public Long getStrategyId() {
        return strategyId;
    }

    public void setStrategyId(Long strategyId) {
        this.strategyId = strategyId;
    }

    @Column(name = "count")
    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    @Column(name = "send_time")
    public String getSendTime() {
        return sendTime;
    }

    public void setSendTime(String sendTime) {
        this.sendTime = sendTime;
    }

    @Column(name = "type")
    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    @Column(name = "title")
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Column(name = "content")
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Column(name = "link_url")
    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    @Column(name = "link_copywriting")
    public String getLinkCopywriting() {
        return linkCopywriting;
    }

    public void setLinkCopywriting(String linkCopywriting) {
        this.linkCopywriting = linkCopywriting;
    }

    @Column(name = "conver_url")
    public String getConverUrl() {
        return converUrl;
    }

    public void setConverUrl(String converUrl) {
        this.converUrl = converUrl;
    }

    @Column(name = "first_title")
    public String getFirstTitle() {
        return firstTitle;
    }

    public void setFirstTitle(String firstTitle) {
        this.firstTitle = firstTitle;
    }

    @Column(name = "small_cover_url")
    public String getSmallCoverUrl() {
        return smallCoverUrl;
    }

    public void setSmallCoverUrl(String smallCoverUrl) {
        this.smallCoverUrl = smallCoverUrl;
    }

    @Column(name = "available")
    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    @Column(name = "created_at")
    public Date getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Column(name = "created_by")
    public String getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    @Column(name = "changed_by")
    public String getChangedBy() {
        return this.changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    @Column(name = "changed_at")
    public Date getChangedAt() {
        return this.changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                          .add("id", id)
                          .add("strategyId", strategyId)
                          .add("count", count)
                          .add("sendTime", sendTime)
                          .add("type", type)
                          .add("title", title)
                          .add("content", content)
                          .add("linkUrl", linkUrl)
                          .add("linkCopywriting", linkCopywriting)
                          .add("converUrl", converUrl)
                          .add("firstTitle", firstTitle)
                          .add("smallCoverUrl", smallCoverUrl)
                          .add("available", available)
                          .add("createdAt", createdAt)
                          .add("createdBy", createdBy)
                          .add("changedBy", changedBy)
                          .add("changedAt", changedAt)
                          .toString();
    }
}
