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
 * 金数据用户问卷调查填写记录
 * @author wangchuan
 * @since V2.18.0
 */
@Table(name = "dr_questionnaire")
@Entity
public class UserQuestionnaire {
    /** 问卷渠道：1.金数据 */
    public static final int CHANNEL_JINSHUJU = 1;

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    /** 医生ID */
    @Column(name = "doctor_id")
    private Long doctorId;

    /** 表单标识 */
    @Column(name = "form")
    private String form;

    /** 表单名 */
    @Column(name = "form_name")
    private String formName;

    /** 问卷渠道：1.金数据 */
    private Integer channel;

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

    public UserQuestionnaire() {
    }

    public UserQuestionnaire(Long doctorId, String form, String formName, Integer channel, String createdBy, String changedBy) {
        this.doctorId = doctorId;
        this.form = form;
        this.formName = formName;
        this.channel = channel;
        this.createdBy = createdBy;
        this.changedBy = changedBy;
        this.createdAt = new Date();
        this.changedAt = new Date();
    }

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

    public String getForm() {
        return form;
    }

    public void setForm(String form) {
        this.form = form;
    }

    public String getFormName() {
        return formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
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

    public Integer getChannel() {
        return channel;
    }

    public void setChannel(Integer channel) {
        this.channel = channel;
    }

}
