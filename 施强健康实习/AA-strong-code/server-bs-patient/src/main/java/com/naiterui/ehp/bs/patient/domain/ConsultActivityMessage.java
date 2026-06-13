package com.naiterui.ehp.bs.patient.domain;

import java.sql.Timestamp;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

/**
 * <pre>
 * 患者活动咨询信息表
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/3/16 下午3:22
 * @since 1.0.0
 */
@SuppressWarnings({ "unused", "WeakerAccess" })
@Entity
@Table(name = "consult_activity_message")
public class ConsultActivityMessage implements java.io.Serializable {
    private static final long serialVersionUID = -1240288819569319551L;

    /**
     * 男
     */
    public static final int GENDER_MEN = 0;
    /**
     * 女
     */
    public static final int GENDER_WOMEN = 1;
    /**
     * The Id.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;
    /**
     * 医生ID
     */
    @Column(name = "doctor_id", nullable = false)
    private Long doctorId;

    /**
     * 患者id
     */
    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    /**
     * 性别0男1女
     */
    @Column(name = "gender", nullable = false)
    private Integer gender;

    /**
     * 出生日期
     */
    @Column(name = "birthday", nullable = false)
    private Timestamp birthday;
    /**
     * 咨询信息
     */
    @Column(name = "consult_message", nullable = false)
    private String consultMessage;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private Date createdAt;
    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;
    /**
     * 修改人
     */
    @Column(name = "changed_by")
    private String changedBy;
    /**
     * 修改时间
     */
    @Column(name = "changed_at")
    private Date changedAt;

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

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Timestamp getBirthday() {
        return birthday;
    }

    public void setBirthday(Timestamp birthday) {
        this.birthday = birthday;
    }

    public String getConsultMessage() {
        return consultMessage;
    }

    public void setConsultMessage(String consultMessage) {
        this.consultMessage = consultMessage;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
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

    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    @Override
    public String toString() {
        return "PatientConsultActivityMessage{" + "id=" + id + ", doctorId=" + doctorId + ", patientId=" + patientId + ", gender=" + gender
                + ", birthday=" + birthday + ", consultMessage=" + consultMessage + ", createdAt=" + createdAt + ", createdBy='" + createdBy + '\''
                + ", changedBy='" + changedBy + '\'' + ", changedAt=" + changedAt + '}';
    }
}
