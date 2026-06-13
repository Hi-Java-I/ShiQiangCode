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
 * 使用权记录
 * @author wangchuan
 * @since V2.19.0
 */
@Table(name = "dr_activity_cdss_account")
@Entity
public class DrActivityCDSSAccount {
    public static final Integer STATUS_LOCK = 0;
    public static final Integer STATUS_NORMAL = 1;

    /** 主键id */
    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    /** 医生id */
    @Column(name = "doctor_id")
    private Long doctorId;
    
    /** 邀请医生id */
    @Column(name = "invite_doctor")
    private Long inviteDoctorId;

    /** 试用天数 */
    @Column(name = "free_days")
    private int freeDays;

    /** 领取天数 */
    @Column(name = "receive_days")
    private int receiveDays;

    /** 使用权状态：0.锁定 1.正常 */
    @Column(name = "status")
    private Integer status;

    /** 是否永久使用权：0.否 1.是 */
    @Column(name = "forever")
    private boolean forever;

    /** 使用权开始使用时间 */
    @Column(name = "start_date")
    private Date startDate;

    /** 使用权结束使用时间 */
    @Column(name = "end_date")
    private Date endDate;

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

    public Long getInviteDoctorId() {
        return inviteDoctorId;
    }

    public void setInviteDoctorId(Long inviteDoctorId) {
        this.inviteDoctorId = inviteDoctorId;
    }

    public int getFreeDays() {
        return freeDays;
    }

    public void setFreeDays(int freeDays) {
        this.freeDays = freeDays;
    }

    public int getReceiveDays() {
        return receiveDays;
    }

    public void setReceiveDays(int receiveDays) {
        this.receiveDays = receiveDays;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public boolean isForever() {
        return forever;
    }

    public void setForever(boolean forever) {
        this.forever = forever;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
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
