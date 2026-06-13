package com.naiterui.ehp.bs.patient.prodocl;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

public class B2CRegister implements Serializable {

    public static final Integer CHANNEL_WX = 3;
    public static final Integer CHANNEL_APP = 6;

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 7627507773294295844L;

    private Long patientId;
    private String unionId;
    private String openId;
    private String nickName;
    private String sex;
    private String subscribe;
    private String unsubscribed;
    private String unsubscribedTime;
    private String province;
    private String city;
    private String language;
    private String country;
    private String headimgurl;
    private Long subscribeTime;
    private Integer channelId;

    public Long getPatientId() {
        return this.patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getUnionId() {
        return this.unionId;
    }

    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

    public String getOpenId() {
        return this.openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public String getNickName() {
        return this.nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    @JsonInclude(Include.NON_NULL)
    public String getSex() {
        return this.sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    @JsonInclude(Include.NON_NULL)
    public String getSubscribe() {
        return this.subscribe;
    }

    public void setSubscribe(String subscribe) {
        this.subscribe = subscribe;
    }

    @JsonInclude(Include.NON_NULL)
    public String getUnsubscribed() {
        return this.unsubscribed;
    }

    public void setUnsubscribed(String unsubscribed) {
        this.unsubscribed = unsubscribed;
    }

    @JsonInclude(Include.NON_NULL)
    public String getUnsubscribedTime() {
        return this.unsubscribedTime;
    }

    public void setUnsubscribedTime(String unsubscribedTime) {
        this.unsubscribedTime = unsubscribedTime;
    }

    @JsonInclude(Include.NON_NULL)
    public String getProvince() {
        return this.province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    @JsonInclude(Include.NON_NULL)
    public String getCity() {
        return this.city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    @JsonInclude(Include.NON_NULL)
    public String getLanguage() {
        return this.language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    @JsonInclude(Include.NON_NULL)
    public String getCountry() {
        return this.country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    @JsonInclude(Include.NON_NULL)
    public String getHeadimgurl() {
        return this.headimgurl;
    }

    public void setHeadimgurl(String headimgurl) {
        this.headimgurl = headimgurl;
    }

    @JsonInclude(Include.NON_NULL)
    public Long getSubscribeTime() {
        return this.subscribeTime;
    }

    public void setSubscribeTime(Long subscribeTime) {
        this.subscribeTime = subscribeTime;
    }

    @JsonInclude(Include.NON_NULL)
    public Integer getChannelId() {
        return this.channelId;
    }

    public void setChannelId(Integer channelId) {
        this.channelId = channelId;
    }

}
