package com.naiterui.ehp.bs.doctor.vo;

import java.util.Map;

import com.naiterui.ehp.bs.doctor.utils.SMSUtil.Template;

/**
 * 短信vo
 * @author fanjiandong
 * @since 1.0.0
 */
public class SmsVO {
    // 阳光化诊金、随访
    public static final int POINT_TYPE = 1;
    // 手机号
    private String phone;
    // 姓名
    private String name;
    // 发送模版
    private Template tmpl;
    // 发送的参数
    private Map<Integer, Integer> parmMap;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Template getTmpl() {
        return tmpl;
    }

    public void setTmpl(Template tmpl) {
        this.tmpl = tmpl;
    }

    public Map<Integer, Integer> getParmMap() {
        return parmMap;
    }

    public void setParmMap(Map<Integer, Integer> parmMap) {
        this.parmMap = parmMap;
    }

    public SmsVO(String phone, String name, Template tmpl, Map<Integer, Integer> parmMap) {
        super();
        this.phone = phone;
        this.name = name;
        this.tmpl = tmpl;
        this.parmMap = parmMap;
    }

}
