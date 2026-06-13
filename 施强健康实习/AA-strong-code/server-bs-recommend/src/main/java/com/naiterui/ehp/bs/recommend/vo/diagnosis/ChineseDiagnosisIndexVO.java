package com.naiterui.ehp.bs.recommend.vo.diagnosis;

import org.apache.commons.lang3.builder.ToStringBuilder;

public class ChineseDiagnosisIndexVO {

    private Long id;
    private String name;
    private String gb21Name;
    private Long doctorId = 0L;
    private String idType;
    private String mainCode;
    private String gb21Code;
    private String attachCode;
    private String alias = "";
    private String commonKeywords = "";
    private Integer weightDef;
    private Integer weightCustom;

    public ChineseDiagnosisIndexVO() {

    }

    public ChineseDiagnosisIndexVO(Long id, Long doctorId, String name) {
        this.id = id;
        this.doctorId = doctorId;
        this.name = name;
        idType = id + "-" + 1;
    }

    public ChineseDiagnosisIndexVO(Long id, String name, String gb21Name, String alias, String commonKeywords, String mainCode, String gb21Code, String attachCode, Integer weightDef, Integer weightCustom) {
        this.id = id;
        this.name = name;
        this.gb21Name = gb21Name;
        idType = id + "-" + 0;
        this.alias = alias;
        this.commonKeywords = commonKeywords;
        this.mainCode = mainCode;
        this.gb21Code = gb21Code;
        this.attachCode = attachCode;
        this.weightDef = weightDef;
        this.weightCustom = weightCustom;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public String getCommonKeywords() {
        return commonKeywords;
    }

    public void setCommonKeywords(String commonKeywords) {
        this.commonKeywords = commonKeywords;
    }

    public String getMainCode() {
        return mainCode;
    }

    public void setMainCode(String mainCode) {
        this.mainCode = mainCode;
    }

    public String getAttachCode() {
        return attachCode;
    }

    public void setAttachCode(String attachCode) {
        this.attachCode = attachCode;
    }

    public Integer getWeightDef() {
        return weightDef;
    }

    public void setWeightDef(Integer weightDef) {
        this.weightDef = weightDef;
    }

    public Integer getWeightCustom() {
        return weightCustom;
    }

    public void setWeightCustom(Integer weightCustom) {
        this.weightCustom = weightCustom;
    }

    public String getGb21Name() {
        return gb21Name;
    }

    public void setGb21Name(String gb21Name) {
        this.gb21Name = gb21Name;
    }

    public String getGb21Code() {
        return gb21Code;
    }

    public void setGb21Code(String gb21Code) {
        this.gb21Code = gb21Code;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

}
