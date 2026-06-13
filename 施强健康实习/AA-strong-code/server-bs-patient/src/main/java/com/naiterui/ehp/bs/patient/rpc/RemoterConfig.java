package com.naiterui.ehp.bs.patient.rpc;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 远程调用地址配置
 * @author Amber
 * @since 1.0.0
 */
@Component("remoteConfig")
public class RemoterConfig {
    /**
     * 判断医患有效会话地址：<code>aliveConsultSession</code>
     */
    @Value("${im.consult.session.alive}")
    private String aliveConsultSession;
    /**
     * 根据活动id获取活动对象
     */
    @Value("${cms.consult.activity}")
    private String cmsConsultActivity;
    /**
     * 根据活动id分页获取医生
     */
    @Value("${cms.consult.activity.doctor}")
    private String cmsConsultActivityDoctor;
    /**
     * 根据活动id和医生id获取医生费用
     */
    @Value("${cms.consult.activity.doctor.cost}")
    private String cmsConsultActivityDoctorCost;

    /**
     * 向医生发送量表提醒请求URL
     */
    @Value("${send.scale.remind.url}")
    private String sendScaleRemindUrl;

    /**
     * 患者扫码量表推送-金数据URL
     */
    @Value("${send.publish.edu.url}")
    private String sendPublishEduUrl;

    /**
     * 设置医生对患者的图文咨询费
     */
    @Value("${doctor.message.charge.add}")
    private String addDoctorMessageChargeUrl;

    /**
     * 线上诊室，用户差评请求url
     */
    @Value("${consult.room.negative.comment.url}")
    private String consultRoomNegativeCommentUrl;

    /**
     * 线上诊室， 获取订单信息请求url
     */
    @Value("${consult.room.order.status.url}")
    private String consultRoomOrderStatusUrl;

    /** 医生资费信息查询 */
    @Value("${doctor.charge.url}")
    private String doctorChargeUrl;

    /** 可选医生城市列表 */
    @Value("${doctor.city.list.url}")
    private String doctorCityListUrl;

    /** 可选医生列表 */
    @Value("${doctor.optional.list.url}")
    private String doctorOptionalListUrl;

    /**
     * 医生详情
     */
    @Value("${doctor.detail.url}")
    private String doctorDetailUrl;

    /** 医生咨询购买数接口 */
    @Value("${consult.order.total.url}")
    private String consultOrderTotalUrl;

    /**
     * 生成医生自定义场景二维码接口
     */
    @Value("${doctor.custom.qrcode.url}")
    private String doctorCustomQrcodeUrl;
    /**
     * 同步患者病历接口
     */
    @Value("${sync.emrdata.url}")
    private String syncEmrDataUrl;
    /**
     * 医生基本信息
     */
    @Value("${doctor.basicinfo.url}")
    private String doctorBasicInfoUrl;

    /**
     * im给医生发送报告
     */
    @Value("${im.report.notice}")
    private String sendReportUrl;

    /**
     * 推荐详情地址
     */
    @Value("${recom.detail.url}")
    private String recomDetailUrl;

    /**
     * 报告通知地址
     */
    @Value("${im.report.notice}")
    private String reportNoticeUrl;

    public String getReportNoticeUrl() {
        return reportNoticeUrl;
    }

    public void setReportNoticeUrl(String reportNoticeUrl) {
        this.reportNoticeUrl = reportNoticeUrl;
    }

    public String getRecomDetailUrl() {
        return recomDetailUrl;
    }

    public void setRecomDetailUrl(String recomDetailUrl) {
        this.recomDetailUrl = recomDetailUrl;
    }

    public String getSendReportUrl() {
        return sendReportUrl;
    }

    public void setSendReportUrl(String sendReportUrl) {
        this.sendReportUrl = sendReportUrl;
    }

    public String getSyncEmrDataUrl() {
        return syncEmrDataUrl;
    }

    public void setSyncEmrDataUrl(String syncEmrDataUrl) {
        this.syncEmrDataUrl = syncEmrDataUrl;
    }

    public String getAliveConsultSession() {
        return aliveConsultSession;
    }

    public void setAliveConsultSession(String aliveConsultSession) {
        this.aliveConsultSession = aliveConsultSession;
    }

    public String getCmsConsultActivity() {
        return cmsConsultActivity;
    }

    public void setCmsConsultActivity(String cmsConsultActivity) {
        this.cmsConsultActivity = cmsConsultActivity;
    }

    public String getCmsConsultActivityDoctor() {
        return cmsConsultActivityDoctor;
    }

    public void setCmsConsultActivityDoctor(String cmsConsultActivityDoctor) {
        this.cmsConsultActivityDoctor = cmsConsultActivityDoctor;
    }

    public String getCmsConsultActivityDoctorCost() {
        return cmsConsultActivityDoctorCost;
    }

    public void setCmsConsultActivityDoctorCost(String cmsConsultActivityDoctorCost) {
        this.cmsConsultActivityDoctorCost = cmsConsultActivityDoctorCost;
    }

    public String getSendScaleRemindUrl() {
        return sendScaleRemindUrl;
    }

    public void setSendScaleRemindUrl(String sendScaleRemindUrl) {
        this.sendScaleRemindUrl = sendScaleRemindUrl;
    }

    public String getSendPublishEduUrl() {
        return sendPublishEduUrl;
    }

    public void setSendPublishEduUrl(String sendPublishEduUrl) {
        this.sendPublishEduUrl = sendPublishEduUrl;
    }

    public String getAddDoctorMessageChargeUrl() {
        return addDoctorMessageChargeUrl;
    }

    public void setAddDoctorMessageChargeUrl(String addDoctorMessageChargeUrl) {
        this.addDoctorMessageChargeUrl = addDoctorMessageChargeUrl;
    }

    public String getConsultRoomNegativeCommentUrl() {
        return consultRoomNegativeCommentUrl;
    }

    public void setConsultRoomNegativeCommentUrl(String consultRoomNegativeCommentUrl) {
        this.consultRoomNegativeCommentUrl = consultRoomNegativeCommentUrl;
    }

    public String getConsultRoomOrderStatusUrl() {
        return consultRoomOrderStatusUrl;
    }

    public void setConsultRoomOrderStatusUrl(String consultRoomOrderStatusUrl) {
        this.consultRoomOrderStatusUrl = consultRoomOrderStatusUrl;
    }

    public String getDoctorChargeUrl() {
        return doctorChargeUrl;
    }

    public void setDoctorChargeUrl(String doctorChargeUrl) {
        this.doctorChargeUrl = doctorChargeUrl;
    }

    public String getDoctorCityListUrl() {
        return doctorCityListUrl;
    }

    public void setDoctorCityListUrl(String doctorCityListUrl) {
        this.doctorCityListUrl = doctorCityListUrl;
    }

    public String getDoctorOptionalListUrl() {
        return doctorOptionalListUrl;
    }

    public void setDoctorOptionalListUrl(String doctorOptionalListUrl) {
        this.doctorOptionalListUrl = doctorOptionalListUrl;
    }

    public String getConsultOrderTotalUrl() {
        return consultOrderTotalUrl;
    }

    public void setConsultOrderTotalUrl(String consultOrderTotalUrl) {
        this.consultOrderTotalUrl = consultOrderTotalUrl;
    }

    public String getDoctorDetailUrl() {
        return doctorDetailUrl;
    }

    public void setDoctorDetailUrl(String doctorDetailUrl) {
        this.doctorDetailUrl = doctorDetailUrl;
    }

    public String getDoctorCustomQrcodeUrl() {
        return doctorCustomQrcodeUrl;
    }

    public void setDoctorCustomQrcodeUrl(String doctorCustomQrcodeUrl) {
        this.doctorCustomQrcodeUrl = doctorCustomQrcodeUrl;
    }

    public String getDoctorBasicInfoUrl() {
        return doctorBasicInfoUrl;
    }

    public void setDoctorBasicInfoUrl(String doctorBasicInfoUrl) {
        this.doctorBasicInfoUrl = doctorBasicInfoUrl;
    }
}
