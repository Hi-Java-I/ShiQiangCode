package com.naiterui.ehp.bs.patient.prodocl;

import java.util.Date;

import javax.persistence.Id;

import com.naiterui.ehp.bp.utils.date.DateUtil;

/**
 * 优惠券发放日志
 * @Description 概述
 * @author Amber E-mail:E-mail地址
 * @version 2015年11月10日 下午1:07:39 by Amber
 */
public class MCouponLog {
    /**
     * 优惠券类型-DM单：<code>COUPON_SOURCE_DM</code>
     */
    public static final int COUPON_SOURCE_DM = 0;
    /**
     * 优惠券类型-首次绑手机号：<code>COUPON_SOURCE_BIND_PHONE</code>
     */
    public static final int COUPON_SOURCE_BIND_PHONE = 1;
    /**
     * 优惠券类型-注册：<code>COUPON_SOURCE_REGIST</code>
     */
    public static final int COUPON_SOURCE_REGIST = 2;
    /**
     * 优惠券类型-每日首次咨询：<code>COUPON_SOURCE_CHAT</code>
     */
    public static final int COUPON_SOURCE_CHAT = 3;
    @Id
    private String id;
    /**
     * <患者id>
     */
    private Long patientId;
    /**
     * <优惠券来源>
     */
    private Integer source;
    /**
     * <用户openId>
     */
    private String openId;
    /**
     * <用户unionId>
     */
    private String unionId;
    /**
     * <发送结果>
     */
    private Integer code;
    /**
     * <优惠券id>
     */
    private String couponId;
    /**
     * <优惠券金额>
     */
    private String couponValue;
    /**
     * <优惠券连接>
     */
    private String couponLink;

    /**
     * 送券结果：<code>couponResult</code>
     */
    private Object couponResult;

    /**
     * <记录时间>
     */
    private Long createAt = new Date().getTime();

    /**
     * 发送时间，格式化处理，便于查询：<code>sendAt</code>
     */
    private String sendAt = DateUtil.formatDate(new Date(), DateUtil.DATE_TIME_FORMAT);

    /**
     * @return Object 取得域 couponResult 的方法。
     */
    public Object getCouponResult() {
        return this.couponResult;
    }

    /**
     * @param couponResult 对域 couponResult 的设置方法.
     */
    public void setCouponResult(Object couponResult) {
        this.couponResult = couponResult;
    }

    /**
     * @return the id
     */
    public String getId() {
        return this.id;
    }

    /**
     * @param id the id to set
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * @return the patientId
     */
    public Long getPatientId() {
        return this.patientId;
    }

    /**
     * @param patientId the patientId to set
     */
    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    /**
     * @return the source
     */
    public Integer getSource() {
        return this.source;
    }

    /**
     * @param source the source to set
     */
    public void setSource(Integer source) {
        this.source = source;
    }

    /**
     * @return the openId
     */
    public String getOpenId() {
        return this.openId;
    }

    /**
     * @param openId the openId to set
     */
    public void setOpenId(String openId) {
        this.openId = openId;
    }

    /**
     * @return the unionId
     */
    public String getUnionId() {
        return this.unionId;
    }

    /**
     * @param unionId the unionId to set
     */
    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

    /**
     * @return the code
     */
    public Integer getCode() {
        return this.code;
    }

    /**
     * @param code the code to set
     */
    public void setCode(Integer code) {
        this.code = code;
    }

    /**
     * @return the couponId
     */
    public String getCouponId() {
        return this.couponId;
    }

    /**
     * @param couponId the couponId to set
     */
    public void setCouponId(String couponId) {
        this.couponId = couponId;
    }

    /**
     * @return the couponValue
     */
    public String getCouponValue() {
        return this.couponValue;
    }

    /**
     * @param couponValue the couponValue to set
     */
    public void setCouponValue(String couponValue) {
        this.couponValue = couponValue;
    }

    /**
     * @return the couponLink
     */
    public String getCouponLink() {
        return this.couponLink;
    }

    /**
     * @param couponLink the couponLink to set
     */
    public void setCouponLink(String couponLink) {
        this.couponLink = couponLink;
    }

    /**
     * @return the createAt
     */
    public Long getCreateAt() {
        return this.createAt;
    }

    /**
     * @param createAt the createAt to set
     */
    public void setCreateAt(Long createAt) {
        this.createAt = createAt;
    }

    /**
     * @return String 取得域 sendAt 的方法。
     */
    public String getSendAt() {
        return this.sendAt;
    }

    /**
     * @param sendAt 对域 sendAt 的设置方法.
     */
    public void setSendAt(String sendAt) {
        this.sendAt = sendAt;
    }

}
