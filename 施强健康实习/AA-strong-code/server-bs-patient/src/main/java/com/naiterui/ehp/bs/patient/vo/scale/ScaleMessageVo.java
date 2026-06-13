package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;

import com.google.common.base.MoreObjects;

/**

 * @Date:2018/11/21
 * @Time:15:39
 * @Version:V1.0
 */
public class ScaleMessageVo implements Serializable {

    private static final long serialVersionUID = -769458828192736177L;
    /**
     * 消息类型 文本1，图文2，模板3
     */
    private Integer type;

    /**
     * 标题
     */
    private String title;
    /**
     *跳转链接文案
     */
    private String linkCopywriting;
    /**
     *跳转链接
     */
    private String linkUrl;
    /**
     *医生id
     */
    private Long doctorId;
    /**
     *医嘱消息描述
     */
    private String remark;
    /**
     * 患者id
     */
    private Long patientId;
    /**
     * 图片地址
     */
    private String picUrl;

    private String openId;

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public String getPicUrl() {
        return picUrl;
    }

    public void setPicUrl(String picUrl) {
        this.picUrl = picUrl;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLinkCopywriting() {
        return linkCopywriting;
    }

    public void setLinkCopywriting(String linkCopywriting) {
        this.linkCopywriting = linkCopywriting;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                          .add("type", type)
                          .add("title", title)
                          .add("linkCopywriting", linkCopywriting)
                          .add("linkUrl", linkUrl)
                          .add("doctorId", doctorId)
                          .add("remark", remark)
                          .add("patientId", patientId)
                          .add("picUrl", picUrl)
                          .toString();
    }
}
