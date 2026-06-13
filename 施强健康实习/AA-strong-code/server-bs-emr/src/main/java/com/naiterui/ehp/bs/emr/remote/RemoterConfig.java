/**
 *
 */
package com.naiterui.ehp.bs.emr.remote;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 远程请求URL
 *
 * @author guoyongxiang
 * @since 2.12.0
 */
@Component
public class RemoterConfig {

    /**
     * 获取医生信息和医生备注患者信息
     */
    @Value("${user.info.url}")
    private String userInfoUrl;
    /**
     * 用户登录校验-医生APP
     */
    @Value("${check.dr.token.url}")
    private String checkDrTokenUrl;
    /**
     * 患者备注姓名反写
     */
    @Value("${patient.remarkname.save.url}")
    private String patientRemarknameSaveUrl;

    /**
     * 获取家庭成员信息
     */
    @Value("${patient.family.url}")
    private String patientFamilyUrl;

    /**
     * 获取私人医生数
     */
    @Value("${patient.personaldoctor.list.url}")
    private String personalDoctorListUrl;

    /**
     * 向im发送患者病例
     */
    @Value("${patient.sendim.case.url}")
    private String sendImPatientCase;

    @Value("${send.noticy.revisit.url}")
    private String sendNotityRevisit;

    @Value("${patient.disease.url}")
    private String patientDiseaseUrl;

    /**
     * 判断家庭成员关系
     */
    @Value("${patient.family.relation}")
    private String patientFamilyRelation;

    /**
     * 推荐服务-删除复购提醒消息
     */
    @Value("${tuijian.rebuy.notice.remove.url}")
    private String rebuyNoticeRemoveUrl;

    @Value("${im.send.doctor.record.url}")
    private String imSendDoctorRecordUrl;

    @Value("${send.patient.update.record}")
    private String sendPatinetUpdateRecord;

    @Value("${recommend.icd10.diagnosis}")
    private String recommendIcd10Diagnosis;

    public String getUserInfoUrl() {
        return this.userInfoUrl;
    }

    public void setUserInfoUrl(String userInfoUrl) {
        this.userInfoUrl = userInfoUrl;
    }

    public String getCheckDrTokenUrl() {
        return this.checkDrTokenUrl;
    }

    public void setCheckDrTokenUrl(String checkDrTokenUrl) {
        this.checkDrTokenUrl = checkDrTokenUrl;
    }

    public String getPatientRemarknameSaveUrl() {
        return this.patientRemarknameSaveUrl;
    }

    public void setPatientRemarknameSaveUrl(String patientRemarknameSaveUrl) {
        this.patientRemarknameSaveUrl = patientRemarknameSaveUrl;
    }

    public String getPatientFamilyUrl() {
        return this.patientFamilyUrl;
    }

    public void setPatientFamilyUrl(String patientFamilyUrl) {
        this.patientFamilyUrl = patientFamilyUrl;
    }

    public String getPersonalDoctorListUrl() {
        return personalDoctorListUrl;
    }

    public void setPersonalDoctorListUrl(String personalDoctorListUrl) {
        this.personalDoctorListUrl = personalDoctorListUrl;
    }

    public void setPersonalDoctorCountUrl(String personalDoctorCountUrl) {
        this.personalDoctorListUrl = personalDoctorCountUrl;
    }

    public String getSendImPatientCase() {
        return sendImPatientCase;
    }

    public void setSendImPatientCase(String sendImPatientCase) {
        this.sendImPatientCase = sendImPatientCase;
    }

    public String getSendNotityRevisit() {
        return sendNotityRevisit;
    }

    public void setSendNotityRevisit(String sendNotityRevisit) {
        this.sendNotityRevisit = sendNotityRevisit;
    }

    public String getPatientDiseaseUrl() {
        return patientDiseaseUrl;
    }

    public void setPatientDiseaseUrl(String patientDiseaseUrl) {
        this.patientDiseaseUrl = patientDiseaseUrl;
    }

    public String getPatientFamilyRelation() {
        return patientFamilyRelation;
    }

    public void setPatientFamilyRelation(String patientFamilyRelation) {
        this.patientFamilyRelation = patientFamilyRelation;
    }

    public String getRebuyNoticeRemoveUrl() {
        return rebuyNoticeRemoveUrl;
    }

    public void setRebuyNoticeRemoveUrl(String rebuyNoticeRemoveUrl) {
        this.rebuyNoticeRemoveUrl = rebuyNoticeRemoveUrl;
    }

    public String getImSendDoctorRecordUrl() {
        return imSendDoctorRecordUrl;
    }

    public void setImSendDoctorRecordUrl(String imSendDoctorRecordUrl) {
        this.imSendDoctorRecordUrl = imSendDoctorRecordUrl;
    }

    public String getSendPatinetUpdateRecord() {
        return sendPatinetUpdateRecord;
    }

    public void setSendPatinetUpdateRecord(String sendPatinetUpdateRecord) {
        this.sendPatinetUpdateRecord = sendPatinetUpdateRecord;
    }

    public String getRecommendIcd10Diagnosis() {
        return recommendIcd10Diagnosis;
    }

    public void setRecommendIcd10Diagnosis(String recommendIcd10Diagnosis) {
        this.recommendIcd10Diagnosis = recommendIcd10Diagnosis;
    }
}
