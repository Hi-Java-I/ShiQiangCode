/**
 * 
 */
package com.naiterui.ehp.bs.recommend.bean;

import static javax.persistence.GenerationType.IDENTITY;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;



/**
 * 预签署信息表
 * @author Ldl 
 * @since 1.0.0
 */
@Entity
@Table(name = "recomm_presign")
public class RecommPresign {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    @Column(name = "doctor_id")
    private Long doctorId;
    @Column(name = "sign_title")
    private String signTitle;
    @Column(name = "cert_no")
    private String certNo;
    @Column(name = "phonenum")
    private String phoneNum;
    @Column(name = "user_name")
    private String userName;
    @Column(name = "sign_photo_name")
    private String signPhotoName;
    @Column(name = "recommend_id")
    private Long recommendId;
    @Column(name = "sign_serial")
    private String signSerial;
    @Column(name = "created_at")
    private Date createdAt;
    @Column(name = "changed_at")
    private Date changedAt;
    @Version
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

    public String getSignTitle() {
        return signTitle;
    }

    public void setSignTitle(String signTitle) {
        this.signTitle = signTitle;
    }

    public String getCertNo() {
        return certNo;
    }

    public void setCertNo(String certNo) {
        this.certNo = certNo;
    }

    public String getPhoneNum() {
        return phoneNum;
    }

    public void setPhoneNum(String phoneNum) {
        this.phoneNum = phoneNum;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getSignPhotoName() {
        return signPhotoName;
    }

    public void setSignPhotoName(String signPhotoName) {
        this.signPhotoName = signPhotoName;
    }


    public String getSignSerial() {
        return signSerial;
    }

    public void setSignSerial(String signSerial) {
        this.signSerial = signSerial;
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

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }


    @Override
    public String toString() {
        return "RecommPresign [id=" + id + ", doctorId=" + doctorId + ", signTitle=" + signTitle + ", certNo=" + certNo + ", phoneNum=" + phoneNum
                + ", userName=" + userName + ", signPhotoName=" + signPhotoName + ", recommendId=" + recommendId + ", signSerial=" + signSerial
                + ", createdAt=" + createdAt + ", changedAt=" + changedAt + ", version=" + version + "]";
    }

    public Long getRecommendId() {
        return recommendId;
    }

    public void setRecommendId(Long recommendId) {
        this.recommendId = recommendId;
    }

}
