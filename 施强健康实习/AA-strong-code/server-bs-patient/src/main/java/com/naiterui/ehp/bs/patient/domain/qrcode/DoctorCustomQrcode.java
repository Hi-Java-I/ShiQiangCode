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
 * 医生自定义二维码
 *

 * @since 2.7.1
 */
@Entity
@Table(name = "doctor_custom_qrcode")
public class DoctorCustomQrcode implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 845084827072132890L;

    private Long id; // 主键
    private Integer qrcodeType; // 二维码类型（1.医生邀请患者2.场景二维码）
    private String name;//二维码名称
    private String qrcodeUrl;   // 二维码链接
    private String qrcodePng;    //二维码图片
    private Long doctorId;      //医生ID
    private Long strageId; // 策略ID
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

    @Column(name = "qrcode_type")
    public Integer getQrcodeType() {
        return qrcodeType;
    }

    public void setQrcodeType(Integer qrcodeType) {
        this.qrcodeType = qrcodeType;
    }

    @Column(name = "name")
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Column(name = "qrcode_url")
    public String getQrcodeUrl() {
        return qrcodeUrl;
    }

    public void setQrcodeUrl(String qrcodeUrl) {
        this.qrcodeUrl = qrcodeUrl;
    }

    @Column(name = "qrcode_png")
    public String getQrcodePng() {
        return qrcodePng;
    }

    public void setQrcodePng(String qrcodePng) {
        this.qrcodePng = qrcodePng;
    }

    @Column(name = "doctor_id")
    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    @Column(name = "strategy_id")
    public Long getStrageId() {
        return strageId;
    }

    public void setStrageId(Long strageId) {
        this.strageId = strageId;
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
                          .add("qrcodeType", qrcodeType)
                          .add("name", name)
                          .add("qrcodeUrl", qrcodeUrl)
                          .add("qrcodePng", qrcodePng)
                          .add("doctorId", doctorId)
                          .add("strageId", strageId)
                          .add("available", available)
                          .add("createdAt", createdAt)
                          .add("createdBy", createdBy)
                          .add("changedBy", changedBy)
                          .add("changedAt", changedAt)
                          .toString();
    }
}
