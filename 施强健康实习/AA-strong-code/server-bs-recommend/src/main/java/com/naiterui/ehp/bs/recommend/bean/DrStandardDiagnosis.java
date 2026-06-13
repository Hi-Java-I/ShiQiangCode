package com.naiterui.ehp.bs.recommend.bean;

import static javax.persistence.GenerationType.IDENTITY;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

/**
 * 标准诊断
 * @author chenlin
 */
@Entity
@Table(name = "dr_standard_diagnosis")
public class DrStandardDiagnosis implements Serializable {

    private static final long serialVersionUID = 4032907293478991280L;
    /**
     * 主键
     */
    private Long id;
    /**
     * 主要编码
     */
    private String mainCode;
    /**
     * 附加编码
     */
    private String attachCode;
    /**
     * 诊断名称
     */
    private String name;
    /**
     * 诊断别名
     */
    private String alias;
    /**
     * 常用搜索词
     */
    private String commonKeywords;
    /**
     * 初识权重(常用诊断，设计上限9)
     */
    private Integer weightDef;
    /**
     * 自定义权重(设计上限51)
     */
    private Integer weightCustom;

    /**
     * 诊断适配性别
     */
    private String adaptationGender;

    /**
     * 乐观锁
     */
    private Integer version;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 更新时间
     */
    private Date changedAt;
    /**
     * 更新人
     */
    private String changedBy;

    /**
     * 数据的版本标识。0（ICD-10以下的诊断数据），1（ICD-10的西医诊断数据）
     */
    private Integer dataVersion;

    public DrStandardDiagnosis() {
    }

    public DrStandardDiagnosis(String mainCode, String attachCode, String name, String alias) {
        super();
        this.mainCode = mainCode;
        this.attachCode = attachCode;
        this.name = name;
        this.alias = alias;
        this.createdAt = new Date();
        this.changedAt = new Date();
    }

    public DrStandardDiagnosis(String mainCode, String name) {
        super();
        this.mainCode = mainCode;
        this.attachCode = "";
        this.name = name;
        this.alias = "";
        this.weightDef = 0;
        this.weightCustom = 0;
        this.version = 0;
        this.createdAt = new Date();
        this.changedAt = new Date();
    }

    @Id
    @Column(name = "id", unique = true, nullable = false)
    @GeneratedValue(strategy = IDENTITY)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Column(name = "main_code")
    public String getMainCode() {
        return mainCode;
    }

    public void setMainCode(String mainCode) {
        this.mainCode = mainCode;
    }

    @Column(name = "attach_code")
    public String getAttachCode() {
        return attachCode;
    }

    public void setAttachCode(String attachCode) {
        this.attachCode = attachCode;
    }

    @Column(name = "name")
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Column(name = "alias")
    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    @Column(name = "common_keywords")
    public String getCommonKeywords() {
        return this.commonKeywords;
    }

    public void setCommonKeywords(String commonKeywords) {
        this.commonKeywords = commonKeywords;
    }

    @Column(name = "weight_def")
    public Integer getWeightDef() {
        return this.weightDef;
    }

    public void setWeightDef(Integer weightDef) {
        this.weightDef = weightDef;
    }

    @Column(name = "weight_custom")
    public Integer getWeightCustom() {
        return this.weightCustom;
    }

    public void setWeightCustom(Integer weightCustom) {
        this.weightCustom = weightCustom;
    }

    @Column(name = "adaptation_gender")
    public String getAdaptationGender() {
        return adaptationGender;
    }

    public void setAdaptationGender(String adaptationGender) {
        this.adaptationGender = adaptationGender;
    }

    @Version
    @Column(name = "version")
    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    @Column(name = "created_at")
    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Column(name = "created_by")
    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    @Column(name = "changed_at")
    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    @Column(name = "changed_by")
    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    @Column(name = "data_version")
    public Integer getDataVersion() {
        return dataVersion;
    }

    public void setDataVersion(Integer dataVersion) {
        this.dataVersion = dataVersion;
    }
}
