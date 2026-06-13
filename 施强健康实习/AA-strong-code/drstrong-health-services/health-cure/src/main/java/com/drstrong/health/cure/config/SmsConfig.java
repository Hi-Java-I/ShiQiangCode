package com.drstrong.health.cure.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @Author Zan
 * @Create 2025/11/18 11:04
 * @ClassName: SmsConfig
 * @Description : 短信相关配置
 */
@Configuration
@Data
public class SmsConfig {

    /**
     * 患者申请电话/视频咨询通知短信模版链接
     * 手机号:模板ID:参数1医生姓名:参数2患者姓名:参数3咨询类别:参数4咨询时间:参数5从电话咨询待办入口确认时间:参数6短链接
     * 短链接参数（跳转医生咨询详情页链接）：?source=37&consultId=1989633117666426882
     * 短链接参数（跳转医生咨询订单详情页链接）：?source=%s&consultId=%s
     */
    @Value("${sms.patient.apply.consult.reservation.notice.link}")
    private String SmsPatientApplyConsultReservationNoticeLink;

    @Deprecated
    @Value("${sms.patient.apply.remark:从电话咨询待办入口确认时间，}")
    private String smsPatientApplyConsultReservationRemark;

    /**
     * 医生确认咨询时间通知短信模版链接
     * ?source=%s&consultId=%s&doctorId=%s
     */
    @Deprecated
    @Value("${sms.doctor.consult.reservation.order.detail.url}")
    private String smsDoctorConsultReservationOrderDetailUrl;

    /**
     * 患者确认咨询订单详情通知短信模版链接
     * ?source=%s&redirect=5consultId=%s&type=%s
     */
    @Value("${sms.patient.consult.reservation.order.detail.url}")
    private String smsPatientConsultReservationOrderDetailUrl;

    /**
     * 跳转视频诊室短信模版链接
     * ?source=%s&redirect=8&consultId=%s&ucDoctorId=%s&roomId=%s
     */
    @Value("${sms.patient.video.consult.reservation.room.detail.url}")
    private String smsPatientVideoConsultReservationRoomDetailUrl;

    /**
     * 患者确认咨询时间通知短信模版链接
     * 手机号:模板ID:参数1医生姓名:参数2咨询类别:参数3确认时间:参数4施强手机号95148:参数5短链接
     * 短链接参数（跳转患者咨询订单详情页链接）：?source=37&redirect=5&consultId=1989633117666426882&type=2
     * 短链接参数（跳转医生咨询订单详情页链接）：?source=%s&redirect=5&consultId=%s&type=%s
     */
    @Value("${sms.patient.consult.reservation.time.confirm.notice.link}")
    private String smsPatientConsultReservationTimeConfirmNoticeLink;

    @Value("${sms.patient.video.consult.reservation.time.confirm.notice.link}")
    private String smsPatientVideoConsultReservationTimeConfirmNoticeLink;

    /**
     * 患者咨询时间调整通知短信模版链接
     * 手机号:模板ID:参数1医生姓名:参数2咨询类别:参数3调整时间:参数4施强手机号95148:参数5短链接
     * 短链接参数（跳转患者咨询订单详情页链接）：?source=37&redirect=5&consultId=1989633117666426882&type=2
     * 短链接参数（跳转医生咨询订单详情页链接）：?source=%s&redirect=5&consultId=%s&type=%s
     */
    @Value("${sms.patient.consult.reservation.time.adjust.notice.link}")
    private String smsPatientConsultReservationTimeAdjustNoticeLink;

    @Value("${sms.patient.video.consult.reservation.time.adjust.notice.link}")
    private String smsPatientVideoConsultReservationTimeAdjustNoticeLink;

    /**
     * 咨询开始前5min，提醒患者
     * 手机号:模板ID:参数1医生姓名:参数2咨询类别:参数3倒数几分钟:参数4施强手机号95148:参数5特殊业务字段，用于做判断，后续消费需要删掉
     */
    @Value("${sms.consult.reservation.patient.notice.link}")
    private String smsConsultReservationPatientNoticeLink;

    /**
     * 咨询开始前5min，提醒医生
     * 手机号:模板ID:参数1患者姓名:参数2咨询类别:参数3倒数几分钟:参数4从电话咨询待办入口拨打电话:参数5短链接:参数6特殊业务字段，用于做判断，后续消费需要删掉
     */
    @Value("${sms.consult.reservation.doctor.notice.link}")
    private String smsConsultReservationDoctorNoticeLink;

    @Deprecated
    @Value("${sms.consult.reservation.doctor.remark:从电话咨询待办入口拨打电话}")
    private String smsConsultReservationDoctorRemark;

    /**
     * 咨询开始前几分钟配置，提醒患者和医生，默认5min
     * 5 * 60
     */
    @Value("${sms.consult.reservation.time.notice.seconds:300}")
    private Long smsConsultReservationTimeNoticeSeconds;

    /**
     * 咨询开始前几分钟配置，默认5min（小于5min文案展示即将开始）
     */
    @Value("${sms.consult.reservation.min.time:5}")
    private Integer smsConsultReservationMinTime;

    /**
     * 咨询最后1min，提醒患者
     * 手机号:模板ID:参数1医生姓名:参数2咨询类别:参数3最后几分钟:参数4 1分钟后电话将自动挂断
     */
    @Value("${sms.consult.reservation.patient.last.time.notice.link}")
    private String smsConsultReservationPatientLastTimeNoticeLink;

    /**
     * 咨询最后1min，提醒医生
     * 手机号:模板ID:参数1患者姓名:参数2咨询类别:参数3最后几分钟:参数4 1分钟后电话将自动挂断
     */
    @Value("${sms.consult.reservation.doctor.last.time.notice.link}")
    private String smsConsultReservationDoctorLastTimeNoticeLink;

    /**
     * 咨询最后1min，提醒患者和医生，默认1min
     */
    @Value("${sms.consult.reservation.last.minute:1}")
    private Integer smsConsultReservationLastMinute;

    /**
     * 咨询已开始，医生初次进入视频诊室，患者未进入
     */
    @Value("${sms.consult.reservation.doctor.first.enter.video.room.notice.link}")
    private String smsConsultReservationDoctorFirstEnterVideoRoomNoticeLink;
}
