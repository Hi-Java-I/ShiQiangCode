package com.naiterui.ehp.bs.recommend.bean;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.persistence.*;
import java.util.Date;

import static javax.persistence.GenerationType.IDENTITY;

@Entity
@Table(name = "chinese_custom_group")
public class ChineseCustomGroup {
    private Long id;
    private Long doctorId;
//    private Long ucDoctorId;
    private String groupName;
    private Date createdAt;
    private Date changedAt;
    private Integer version;
    private Integer invalid;

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Basic
    @Column(name = "doctor_id", nullable = false)
    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }
//    @Basic
//    @Column(name = "uc_doctor_id", nullable = false)
//    public Long getUcDoctorId() {
//        return ucDoctorId;
//    }
//
//    public void setUcDoctorId(Long ucDoctorId) {
//        this.ucDoctorId = ucDoctorId;
//    }

    @Basic
    @Column(name = "group_name", nullable = false, length = 200)
    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    @Basic
    @Column(name = "created_at", nullable = false)
    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Basic
    @Column(name = "changed_at", nullable = false)
    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    @Basic
    @Version
    @Column(name = "version", nullable = false)
    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    @Basic
    @Column(name = "invalid", nullable = false)
    public Integer getInvalid() {
        return invalid;
    }

    public void setInvalid(Integer invalid) {
        this.invalid = invalid;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        ChineseCustomGroup that = (ChineseCustomGroup) o;

        return new EqualsBuilder()
                .append(id, that.id)
                .append(doctorId, that.doctorId)
                .append(groupName, that.groupName)
                .append(createdAt, that.createdAt)
                .append(changedAt, that.changedAt)
                .append(version, that.version)
                .append(invalid, that.invalid)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(doctorId)
                .append(groupName)
                .append(createdAt)
                .append(changedAt)
                .append(version)
                .append(invalid)
                .toHashCode();
    }
}
