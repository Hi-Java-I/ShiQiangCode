package com.naiterui.ehp.bs.doctor.domain;

import static javax.persistence.GenerationType.IDENTITY;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * @author heichou
 * @date 2018/11/15 15:59
 * @since 1.0.0
 */
@Table(name = "dr_notify_template")
@Entity
public class DrNotifyTemplate implements Serializable {

    private static final long serialVersionUID = 4017867284645467936L;

    /**
     * 主键
     */
    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;
    /**
     * 消息分类
     */
    @Column(name = "notify_type")
    private Integer notifyType;
    /**
     * 消息类型 1:push消息 2：应用内通知 3：账户动态
     */
    @Column(name = "template_type")
    private Integer templateType;
    /**
     * 消息模板
     */
    @Column(name = "message")
    private String message;
    /**
     * 消息跳转位置
     */
    @Column(name = "jump")
    private String jump;
    /**
     * 消息跳转参数
     */
    @Column(name = "jump_param")
    private String jumpParam;
    /**
     * 消息链接替换字段
     */
    @Column(name = "format")
    private String format;
    /**
     * 消息链接跳转位置
     */
    @Column(name = "link_jump")
    private String linkJump;
    /**
     * 消息链接跳转参数（常量存放）
     */
    @Column(name = "link_jump_param")
    private String linkJumpParam;
    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private Date createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNotifyType() {
        return notifyType;
    }

    public void setNotifyType(Integer notifyType) {
        this.notifyType = notifyType;
    }

    public Integer getTemplateType() {
        return templateType;
    }

    public void setTemplateType(Integer templateType) {
        this.templateType = templateType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getJump() {
        return jump;
    }

    public void setJump(String jump) {
        this.jump = jump;
    }

    public String getJumpParam() {
        return jumpParam;
    }

    public void setJumpParam(String jumpParam) {
        this.jumpParam = jumpParam;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getLinkJump() {
        return linkJump;
    }

    public void setLinkJump(String linkJump) {
        this.linkJump = linkJump;
    }

    public String getLinkJumpParam() {
        return linkJumpParam;
    }

    public void setLinkJumpParam(String linkJumpParam) {
        this.linkJumpParam = linkJumpParam;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
