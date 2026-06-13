package com.drstrong.health.cure.properties;

import com.drstrong.health.common.vo.cure.ReservationTimeVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

@Component
@Data
@Slf4j
public class ConsultReservationProperties {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${default.phone.reservation.time:[\n" +
            "    {\"start\": \"07:00\", \"end\": \"09:00\"},\n" +
            "    {\"start\": \"09:00\", \"end\": \"11:00\"},\n" +
            "    {\"start\": \"11:00\", \"end\": \"13:00\"},\n" +
            "    {\"start\": \"13:00\", \"end\": \"15:00\"},\n" +
            "    {\"start\": \"15:00\", \"end\": \"17:00\"},\n" +
            "    {\"start\": \"17:00\", \"end\": \"19:00\"},\n" +
            "    {\"start\": \"19:00\", \"end\": \"21:00\"},\n" +
            "    {\"start\": \"21:00\", \"end\": \"23:00\"},\n" +
            "    {\"start\": \"23:00\", \"end\": \"24:00\"}\n" +
            "  ]}")
    private String defaultPhoneReservationTime;

    /**
     * 咨询未确认/未通话提醒 topic
     */
    @Value(value = "${health.cure.consult.reservation.remind.topic}")
    private String consultReservationRemindTopic;

    /**
     * 生成电话咨询工单topic
     */
    @Value(value = "${health.cure.phone.consult.reservation.confirm.topic}")
    private String phoneConsultReservationConfirmTopic;


    @Value(value = "${health.cure.complete.consult.reservation.confirm.topic}")
    @Deprecated
    private String completePhoneConsultTopic;

    /**
     * 完成电话咨询工单tag
     */
    @Value(value = "${health.cure.complete.consult.reservation.tag:tagId_complete_phone_consult_event}")
    private String completePhoneConsultEventTag;

    @Value(value = "${assistant.phone.consult.reservation.confirm.delay.seconds:60}")
    private Integer assistantPhoneConsultReservationConfirmSeconds;

    @Value(value = "${effective.call.Duration:6}")
    private Integer effectiveCallDuration;

    @Value(value = "${phone.consult.not.accepted.delay.seconds:600}")
    private Integer phoneConsultNotAcceptedDelaySeconds;

    @Value(value = "${doctor.timeout.no.accept.phone.consult.toPatient:您购买的%s医生的电话咨询医生未接诊，本次咨询已取消，咨询费将原路退还至您的账户。}")
    private String doctorTimeOutNoAcceptPhoneConsultToPatient;

    @Value(value = "${doctor.timeout.no.accept.phone.consult.toDoctor:患者购买的电话咨询服务，超时未接诊，服务已结束}")
    private String doctorTimeOutNoAcceptPhoneConsultToDoctor;

    @Value(value = "${doctor.timeout.no.accept.video.consult.toPatient:您购买的%s医生的视频咨询医生未接诊，本次咨询已取消，咨询费将原路退还至您的账户。}")
    private String doctorTimeOutNoAcceptVideoConsultToPatient;

    @Value(value = "${doctor.timeout.no.accept.video.consult.toDoctor:患者购买的视频咨询服务，超时未接诊，服务已结束}")
    private String doctorTimeOutNoAcceptVideoConsultToDoctor;

    @Value(value = "${doctor.timeout.no.accept.phone.consult.toAssistant:医生在忙未接诊，咨询已关闭}")
    private String doctorTimeOutNoAcceptPhoneConsultToAssistant;

    @Value(value = "${phone.consult.confirm.after.delay.second:86400}")
    private Integer phoneConsultConfirmAfterDelaySecond;

    @Value(value = "${bd.call.doctor.record.text:%s 拨打虚拟电话给医生}")
    private String bdCallDoctorRecordText;

    @Value("${scale.wx.msg.platform:2}")
    private Integer platformId = 2;

    @Value("${scale.fill.remind.msg.templateId:34}")
    private Integer scalePhoneConsultTemplateId;

    @Value("${cure.consult.reservation.info.page:/pages/inquiry/phoneInquiry/details?consultId=%s&fromWechat=1}")
    private String consultReservationInfoPage;

    /**
     * MM月DD日 hh:mm
     */
    @Value("${scale.remind.join.msg:医生已确认电话咨询时间：%s}")
    private String confirmPhoneConsultMsg;

    @Value("${scale.remind.join.video.msg:医生已确认视频咨询时间：%s}")
    private String confirmVideoConsultMsg;

    @Value("${phone.consult.time.out.no.confirm.msg.content:电话咨询未在您期望时间内确认，可继续等待或操作取消}")
    private String phoneConsultTimeOutNoConfirmMsgContent;

    @Value("${phone.consult.confirm.time.no.start.msg.content:电话咨询未在确认时间发起，可继续等待或操作取消}")
    private String phoneConsultConfirmTimeNoStartMsgContent;

    @Value("${video.consult.time.out.no.confirm.msg.content:视频咨询未在您期望时间内确认，可继续等待或操作取消}")
    private String videoConsultTimeOutNoConfirmMsgContent;

    @Value("${video.consult.confirm.time.no.start.msg.content:视频咨询未在确认时间发起，可继续等待或操作取消}")
    private String videoConsultConfirmTimeNoStartMsgContent;

    @Value("${consult.reservation.last.minute.msg:本次咨询还剩最后%s分钟，%s分钟后电话将自动挂断}")
    private String consultReservationLastMinuteMsg;

    @Value("${consult.meeting.invitation.text:正在向你发起视频，请尽快进入诊室}")
    private String consultMeetingInvitationText;

    @Value("${patient.video.consult.max.invitation.count:3}")
    private Integer patientVideoConsultMaxInvitationCount;

    @Value("${patient.video.consult.invitation.interval.seconds:180}")
    private Integer patientVideoConsultInvitationIntervalSeconds;

    @Value("${room.operation.guide.to.patient:https://cms.drstrong.cn/static/appStatic/banner.html?banner=https://file.drstrong.cn/frontend/activity/1764656258848.png}")
    private String roomOperationGuideToPatient;

    @Value("${phone.video.consult.end.msg.switch:true}")
    private Boolean phoneOrVideoConsultEndMsgSwitch;

    @Value("${room.admin.account:administrator}")
    private String roomAdminAccount;

    public List<ReservationTimeVO.TimeRange> getDefaultTimeRanges() {
        try {
            return objectMapper.readValue(
                    defaultPhoneReservationTime,
                    new TypeReference<List<ReservationTimeVO.TimeRange>>() {
                    }
            );
        } catch (Exception e) {
            log.error("解析电话预约时间段配置失败: {}", defaultPhoneReservationTime, e);
            return Collections.emptyList();
        }
    }

    public LocalTime parseTime(String time) {
        if ("24:00".equals(time)) {
            return LocalTime.of(23, 59, 59);
        }
        return LocalTime.parse(time);
    }
}
