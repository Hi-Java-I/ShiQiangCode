package com.naiterui.ehp.bs.recommend.bean;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.persistence.*;
import java.util.Date;

import static javax.persistence.GenerationType.IDENTITY;

@Entity
@Table(name = "chinese_diagnosis")
public class ChineseDiagnosis {
    private Long id;
    private String code;
    private String gb21Code;
    private String name;
    private String gb21Name;
    private String synonym;
    private String pinyin;
    private String adaptationGender;
    private Long parentId;
    private Date createdAt;
    private String createdBy;
    private Date changedAt;
    private String changedBy;
    private Integer version;

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = IDENTITY)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Basic
    @Column(name = "code", nullable = false, length = 200)
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Basic
    @Column(name = "name", nullable = false, length = 200)
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Basic
    @Column(name = "gb21_code", nullable = false, length = 200)
    public String getGb21Code() {
        return gb21Code;
    }

    public void setGb21Code(String gb21Code) {
        this.gb21Code = gb21Code;
    }

    @Basic
    @Column(name = "gb21_name", nullable = false, length = 200)
    public String getGb21Name() {
        return gb21Name;
    }

    public void setGb21Name(String gb21Name) {
        this.gb21Name = gb21Name;
    }

    @Basic
    @Column(name = "synonym", nullable = false, length = 1000)
    public String getSynonym() {
        return synonym;
    }

    public void setSynonym(String synonym) {
        this.synonym = synonym;
    }

    @Basic
    @Column(name = "pinyin", nullable = false, length = 200)
    public String getPinyin() {
        return pinyin;
    }

    public void setPinyin(String pinyin) {
        this.pinyin = pinyin;
    }

    @Basic
    @Column(name = "parent_id", nullable = false)
    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    @Column(name = "adaptation_gender")
    public String getAdaptationGender() {
        return adaptationGender;
    }

    public void setAdaptationGender(String adaptationGender) {
        this.adaptationGender = adaptationGender;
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
    @Column(name = "created_by", nullable = false, length = 45)
    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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
    @Column(name = "changed_by", nullable = false, length = 45)
    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    @Basic
    @Column(name = "version", nullable = false)
    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        ChineseDiagnosis that = (ChineseDiagnosis) o;

        return new EqualsBuilder()
                .append(id, that.id)
                .append(code, that.code)
                .append(gb21Code,that.gb21Code)
                .append(name, that.name)
                .append(gb21Name,that.gb21Name)
                .append(synonym, that.synonym)
                .append(pinyin, that.pinyin)
                .append(parentId, that.parentId)
                .append(createdAt, that.createdAt)
                .append(createdBy, that.createdBy)
                .append(changedAt, that.changedAt)
                .append(changedBy, that.changedBy)
                .append(version, that.version)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(code)
                .append(gb21Code)
                .append(name)
                .append(gb21Name)
                .append(synonym)
                .append(pinyin)
                .append(parentId)
                .append(createdAt)
                .append(createdBy)
                .append(changedAt)
                .append(changedBy)
                .append(version)
                .toHashCode();
    }
}
