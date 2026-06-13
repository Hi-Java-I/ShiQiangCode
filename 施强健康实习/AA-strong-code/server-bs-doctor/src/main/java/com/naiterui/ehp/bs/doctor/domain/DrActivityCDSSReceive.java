package com.naiterui.ehp.bs.doctor.domain;

import static javax.persistence.GenerationType.IDENTITY;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

/**
 * 使用权领取记录
 * @author wangchuan
 * @since V2.19.0
 */
@Table(name = "dr_activity_cdss_receive")
@Entity
public class DrActivityCDSSReceive {
    /** 主键id */
    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    /** 医生id */
    @Column(name = "invite_doctor")
    private Long doctorId;
    
    /** 被邀请人手机号 */
    @Column(name = "phone")
    private String phone;

    /** 领取天数 */
    @Column(name = "days")
    private int days;

    /** 创建时间 */
    @Column(name = "created_at")
    private Date createdAt;

    /** 修改时间 */
    @Column(name = "changed_at")
    private Date changedAt;

    /** 创建人 */
    @Column(name = "created_by")
    private String createdBy;

    /** 修改人 */
    @Column(name = "changed_by")
    private String changedBy;

    /** 版本控制 */
    @Version
    @Column(name = "version")
    private Integer version;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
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

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
