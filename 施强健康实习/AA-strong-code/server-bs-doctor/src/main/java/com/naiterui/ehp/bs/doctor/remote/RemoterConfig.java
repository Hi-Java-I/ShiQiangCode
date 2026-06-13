/**
 *
 */
package com.naiterui.ehp.bs.doctor.remote;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 远程请求URL
 * @author guoyongxiang
 * @since 2.12.0
 */
@Component("remoteConfig")
public class RemoterConfig {
    /** 获取主诉既往史标识 */
    @Value("${emr.record.required}")
    private String emrRecordRequired;

    @Value("${emr.recordId.url}")
    private String emrRecordIdUrl;


    /** 获取医生对应的标签ID列表 */
    @Value("${doctor.label.id.list.url}")
    private String doctorLabelIdListUrl;

    /** 更新临床诊断 */
    @Value("${diagnosis.update.url}")
    private String diagnosisUpdateUrl;

    /** 判断给定医生ID列表每个医生是否包含指定标签 */
    @Value("${doctor.is.contain.label.url}")
    private String judgeDoctorsContainLabelUrl;

    /** 获取活动咨询订单 */
    @Value("${activity.consult.order.url}")
    private String activityConsultOrderUrl;

    /**
     * 通知列表地址
     */
    @Value("${data.remind.notify.list}")
    private String dataRemindNotifyList;
    /**
     * 患者列表地址
     */
    @Value("${data.remind.patien.list}")
    private String dataRemindPatienList;


    /**
     * 获取备案医生权限
     */
    @Value("${doctor.record.authority.detail}")
    private String doctorRecordAuthorityDetail;


    /** 获取短URL */
    @Value("${short.url.get}")
    private String generateShortUrl;

    /** 添加诊疗记录 */
    @Value("${record.add.url}")
    private String recordAddUrl;

    /** 更新诊疗记录 */
    @Value("${record.update.url}")
    private String recordUpdateUrl;

    /** 查询诊疗记录 */
    @Value("${record.qeury.url}")
    private String recordQueryUrl;

    /** 查询病历页筛选条件 */
    @Value("${screen.qeury.url}")
    private String screenQueryUrl;

    /** 提醒患者发送病历 */
    @Value("${remind.patient.send.url}")
    private String remindPatientSendUrl;

    /** 判断是否本人 */
    @Value("${patient.family.relation}")
    private String judgeOneselfUrl;

    /** 给医生添加标签 */
    @Value("${cms.doctor.label.url}")
    private String doctorLabelUrl;

    /** 推荐信息 */
    @Value("${tuijian.getRecom.url}")
    private String recomInfoUrl;

    /** 获取标准诊断 */
    @Value("${recom.standard.diagnosis.list.url}")
    private String standardDiagnosisListUrl;

    @Value("${wechat.invite.patient.url}")
    private String inviteCodeUrl;

    public String getInviteCodeUrl() {
        return inviteCodeUrl;
    }

    public void setInviteCodeUrl(String inviteCodeUrl) {
        this.inviteCodeUrl = inviteCodeUrl;
    }



    public String getEmrRecordRequired() {
        return emrRecordRequired;
    }

    public void setEmrRecordRequired(String emrRecordRequired) {
        this.emrRecordRequired = emrRecordRequired;
    }



    public String getDoctorLabelIdListUrl() {
        return doctorLabelIdListUrl;
    }

    public void setDoctorLabelIdListUrl(String doctorLabelIdListUrl) {
        this.doctorLabelIdListUrl = doctorLabelIdListUrl;
    }

    public String getDiagnosisUpdateUrl() {
        return diagnosisUpdateUrl;
    }

    public void setDiagnosisUpdateUrl(String diagnosisUpdateUrl) {
        this.diagnosisUpdateUrl = diagnosisUpdateUrl;
    }

    public String getJudgeDoctorsContainLabelUrl() {
        return judgeDoctorsContainLabelUrl;
    }

    public void setJudgeDoctorsContainLabelUrl(String judgeDoctorsContainLabelUrl) {
        this.judgeDoctorsContainLabelUrl = judgeDoctorsContainLabelUrl;
    }

    public String getActivityConsultOrderUrl() {
        return activityConsultOrderUrl;
    }

    public void setActivityConsultOrderUrl(String activityConsultOrderUrl) {
        this.activityConsultOrderUrl = activityConsultOrderUrl;
    }


    public String getEmrRecordIdUrl() {
        return emrRecordIdUrl;
    }

    public void setEmrRecordIdUrl(String emrRecordIdUrl) {
        this.emrRecordIdUrl = emrRecordIdUrl;
    }


    public String getDataRemindNotifyList() {
        return dataRemindNotifyList;
    }

    public void setDataRemindNotifyList(String dataRemindNotifyList) {
        this.dataRemindNotifyList = dataRemindNotifyList;
    }

    public String getDataRemindPatienList() {
        return dataRemindPatienList;
    }

    public void setDataRemindPatienList(String dataRemindPatienList) {
        this.dataRemindPatienList = dataRemindPatienList;
    }



    public String getDoctorRecordAuthorityDetail() {
        return doctorRecordAuthorityDetail;
    }



    public void setDoctorRecordAuthorityDetail(String doctorRecordAuthorityDetail) {
        this.doctorRecordAuthorityDetail = doctorRecordAuthorityDetail;
    }



    public String getGenerateShortUrl() {
        return generateShortUrl;
    }

    public void setGenerateShortUrl(String generateShortUrl) {
        this.generateShortUrl = generateShortUrl;
    }

    public String getRecordAddUrl() {
        return recordAddUrl;
    }

    public void setRecordAddUrl(String recordAddUrl) {
        this.recordAddUrl = recordAddUrl;
    }

    public String getRecordUpdateUrl() {
        return recordUpdateUrl;
    }

    public void setRecordUpdateUrl(String recordUpdateUrl) {
        this.recordUpdateUrl = recordUpdateUrl;
    }

    public String getRecordQueryUrl() {
        return recordQueryUrl;
    }

    public void setRecordQueryUrl(String recordQueryUrl) {
        this.recordQueryUrl = recordQueryUrl;
    }

    public String getScreenQueryUrl() {
        return screenQueryUrl;
    }

    public void setScreenQueryUrl(String screenQueryUrl) {
        this.screenQueryUrl = screenQueryUrl;
    }

    public String getRemindPatientSendUrl() {
        return remindPatientSendUrl;
    }

    public void setRemindPatientSendUrl(String remindPatientSendUrl) {
        this.remindPatientSendUrl = remindPatientSendUrl;
    }

    public String getJudgeOneselfUrl() {
        return judgeOneselfUrl;
    }

    public void setJudgeOneselfUrl(String judgeOneselfUrl) {
        this.judgeOneselfUrl = judgeOneselfUrl;
    }

    public String getRecomInfoUrl() {
        return recomInfoUrl;
    }

    public void setRecomInfoUrl(String recomInfoUrl) {
        this.recomInfoUrl = recomInfoUrl;
    }

    public String getDoctorLabelUrl() {
        return doctorLabelUrl;
    }

    public void setDoctorLabelUrl(String doctorLabelUrl) {
        this.doctorLabelUrl = doctorLabelUrl;
    }

    public String getStandardDiagnosisListUrl() {
        return standardDiagnosisListUrl;
    }

    public void setStandardDiagnosisListUrl(String standardDiagnosisListUrl) {
        this.standardDiagnosisListUrl = standardDiagnosisListUrl;
    }

}
