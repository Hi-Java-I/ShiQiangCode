package com.naiterui.ehp.bs.patient.vo.requestparam;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.naiterui.ehp.bs.patient.utils.StringUtil;

/**
 * 患者微信相关信息
 *
 * @version 2015年6月20日 上午10:15:09 by Amber
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class WXParam {
    private String subscribe;
    private String openid;
    private String nickname;
    private Integer sex;
    private String language;
    private String city;
    private String province;
    private String country;
    private String headimgurl;
    @JsonProperty("subscribe_time")
    private String subscribeTime;
    private String unionid;
    private String remark;
    private String groupid;

    public String getSubscribe() {
        return this.subscribe;
    }

    public void setSubscribe(String subscribe) {
        this.subscribe = subscribe;
    }

    public String getOpenid() {
        return this.openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getNickname() {
        return this.nickname;
    }

    public void setNickname(String nickname) {
        // 微信昵称去emoji表情特殊编码处理
        nickname = StringUtil.handleEmoji(nickname);
        if (StringUtils.isEmpty(nickname)) {
            nickname = "互联网医院患者";
        }
        this.nickname = nickname;
    }

    public Integer getSex() {
        if (this.sex == null || this.sex == 0) { // 微信0为未知，null也为位置
            return 2;
        } else if (this.sex == 2) {  // 微信2为女
            return 0;
        } else if (this.sex == 1) {  // 1为男
            return 1;
        }
        // 默认返回未知
        return 2;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }

    public String getLanguage() {
        return this.language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getCity() {
        return this.city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getProvince() {
        return this.province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCountry() {
        return this.country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getHeadimgurl() {
        return this.headimgurl;
    }

    public void setHeadimgurl(String headimgurl) {
        this.headimgurl = headimgurl;
    }

    public String getUnionId() {
        return this.unionid;
    }

    public void setUnionid(String unionid) {
        this.unionid = unionid;
    }

    public String getRemark() {
        return this.remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getGroupid() {
        return this.groupid;
    }

    public void setGroupid(String groupid) {
        this.groupid = groupid;
    }

    public boolean selfValidate() {
        return !(this.openid == null || this.unionid == null);
    }

    public String getSubscribeTime() {
        return this.subscribeTime;
    }

    public void setSubscribeTime(String subscribeTime) {
        this.subscribeTime = subscribeTime;
    }
}
