package com.naiterui.ehp.bs.doctor.domain;

import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "dr_ocr_identify")
public class OcrIdentify {

    /**
     * 识别成功
     */
    public static final String SUCCESS = "normal";

    /**
     * 类型：1 人工审核 2 通过 3:失败
     */
    public static final int ENUM_TYPE_ADOPT = 2;

    /**
     * 类型：1 人工审核 2 通过 3:失败
     */
    public static final int ENUM_TYPE_FAIL = 3;

    /**
     * 类型：1 人工审核 2 通过 3:失败
     */
    public static final int ENUM_TYPE_MANUAL_AUDIT = 1;

    /**
     * 识别结果不一致
     */
    public static final int STATUS_ATYPISM = 2;

    /**
     * 识别结果一致
     */
    public static final int STATUS_AGREEMENT = 1;

    private long id;

    /**
     * 医生ID
     */
    private long doctorId;

    /**
     * 身份证正面识别结果
     */
    private String front;

    /**
     * 身份证正面-风险类型
     */
    private String frontRiskType;

    /**
     * 身份证反面识别结果
     */
    private String back;

    /**
     * 身份证反面-风险类型
     */
    private String backRiskType;

    /**
     * 识别结果是否一致(1:一致 2:不一致)
     */
    private int resultStatus;

    /**
     * 身份证号
     */
    private String idNo;

    /**
     * 姓名
     */
    private String name;

    /**
     * 地址
     */
    private String address;

    /**
     * 身份证有效期
     */
    private String idTermValidity;

    /**
     * 创建时间
     */
    private Date createdAt;

    /** 修改时间 */
    private Date changedAt;

    /**
     * 版本号
     */
    private Integer version;

    @Id
    @Column(name = "id", nullable = false)
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @Basic
    @Column(name = "doctor_id", nullable = false)
    public long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(long doctorId) {
        this.doctorId = doctorId;
    }

    @Basic
    @Column(name = "front", length = 32)
    public String getFront() {
        return front;
    }

    public void setFront(String front) {
        this.front = front;
    }

    @Basic
    @Column(name = "front_risk_type", length = 32)
    public String getFrontRiskType() {
        return frontRiskType;
    }

    public void setFrontRiskType(String frontRiskType) {
        this.frontRiskType = frontRiskType;
    }

    @Basic
    @Column(name = "back_risk_type", length = 32)
    public String getBackRiskType() {
        return backRiskType;
    }

    public void setBackRiskType(String backRiskType) {
        this.backRiskType = backRiskType;
    }

    @Basic
    @Column(name = "back", length = 32)
    public String getBack() {
        return back;
    }

    public void setBack(String back) {
        this.back = back;
    }

    @Basic
    @Column(name = "result_status", nullable = false)
    public int getResultStatus() {
        return resultStatus;
    }

    public void setResultStatus(int resultStatus) {
        this.resultStatus = resultStatus;
    }

    @Basic
    @Column(name = "id_no", length = 32)
    public String getIdNo() {
        return idNo;
    }

    public void setIdNo(String idNo) {
        this.idNo = idNo;
    }

    @Basic
    @Column(name = "name", length = 20)
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Basic
    @Column(name = "address", length = 50)
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Basic
    @Column(name = "id_term_validity")
    public String getIdTermValidity() {
        return idTermValidity;
    }

    public void setIdTermValidity(String idTermValidity) {
        this.idTermValidity = idTermValidity;
    }

    @Basic
    @Column(name = "created_at", nullable = true)
    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Column(name = "changed_at")
    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    @Basic
    @Version
    @Column(name = "version", nullable = true)
    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    @Override
    public String toString() {
        return "OcrIdentify{" + "id=" + id + ", doctorId=" + doctorId + ", front='" + front + '\'' + ", frontRiskType='" + frontRiskType + '\''
                + ", back='" + back + '\'' + ", backRiskType='" + backRiskType + '\'' + ", resultStatus=" + resultStatus + ", idNo='" + idNo + '\''
                + ", name='" + name + '\'' + ", address='" + address + '\'' + ", idTermValidity=" + idTermValidity + ", createdAt=" + createdAt
                + ", version=" + version + '}';
    }
}
