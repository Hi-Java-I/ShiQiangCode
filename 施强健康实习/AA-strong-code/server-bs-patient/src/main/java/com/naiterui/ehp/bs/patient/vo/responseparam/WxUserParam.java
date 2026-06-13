package com.naiterui.ehp.bs.patient.vo.responseparam;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.patient.utils.StringUtil;

/**
 * 患者微信相关信息
 *
 * @author chenlin
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class WxUserParam {

    private String openid;
    private String nickname;
    private Integer sex;
    private String province;
    private String city;
    private String country;
    private String headimgurl;
    private String unionid;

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
        } else if (this.sex == 2) {  // 微信0为女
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

    public String getProvince() {
        return this.province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return this.city;
    }

    public void setCity(String city) {
        this.city = city;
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

    public String getUnionid() {
        return this.unionid;
    }

    public void setUnionid(String unionid) {
        this.unionid = unionid;
    }

    public boolean selfValidate() {
        return !(this.openid == null || this.unionid == null);

    }
}
