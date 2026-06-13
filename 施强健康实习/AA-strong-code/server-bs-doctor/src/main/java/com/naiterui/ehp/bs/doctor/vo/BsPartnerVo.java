package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 商务代表合作方基础信息

 * @version 2016年4月7日 上午11:29:02 by linhf
 */
public class BsPartnerVo implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;
    /**
     * 是否显示商品佣金指数：1-是
     */
    public static final int BS_PARTNER_SHOW_GOODS_COMMISSION_TRUE = 1;
    /**
     * 是否显示商品佣金指数：0-否
     */
    public static final int BS_PARTNER_SHOW_GOODS_COMMISSION_FALSE = 0;
    /**
     * 是否发送短信：0-否，1-是
     */
    public static final int BS_PARTNER_SEND_SMS_TRUE = 1;
    /**
     * 是否发送短信：0-否，1-是
     */
    public static final int BS_PARTNER_SEND_SMS_FALSE = 0;
    /**
     * 主键ID：<code>id</code>
     */
    private Long id;
    /**
     * 合作方名称：<code>name</code>
     */
    private String name;
    /**
     * 状态(0,禁用；1,启用)：<code>status</code>
     */
    private int status;
    /**
     * 创建时间：<code>createdAt</code>
     */
    private Date createdAt;
    /**
     * 修改时间：<code>changedAt</code>
     */
    private Date changedAt;
    /**
     * 创建人：<code>createdBy</code>
     */
    private String createdBy;
    /**
     * 修改人：<code>changedBy</code>
     */
    private String changedBy;
    /**
     * 是否默认合作方 0:否；1:是：<code>isDefault</code>
     */
    private int isDefault;
    /**
     * 是否默认合作方(下拉框显示是否默认) 0:否；1:是：<code>displayDefault</code>
     */
    private int displayDefault;
    /**
     * 是否显示商品佣金指数：0-否，1-是：<code>showGoodsCommission</code>
     */
    private int showGoodsCommission;
    /**
     * 是否发送短信：0-否，1-是
     */
    private int sendSMS;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public int getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(int isDefault) {
        this.isDefault = isDefault;
    }

    public int getDisplayDefault() {
        return displayDefault;
    }

    public void setDisplayDefault(int displayDefault) {
        this.displayDefault = displayDefault;
    }

    public int getShowGoodsCommission() {
        return showGoodsCommission;
    }

    public void setShowGoodsCommission(int showGoodsCommission) {
        this.showGoodsCommission = showGoodsCommission;
    }

    public int getSendSMS() {
        return sendSMS;
    }

    public void setSendSMS(int sendSMS) {
        this.sendSMS = sendSMS;
    }

}
