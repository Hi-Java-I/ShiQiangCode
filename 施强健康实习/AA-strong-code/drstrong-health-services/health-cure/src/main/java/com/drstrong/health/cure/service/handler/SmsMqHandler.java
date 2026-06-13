package com.drstrong.health.cure.service.handler;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.MeetingRoomBizTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.SmsCommonUtil;
import com.drstrong.health.cure.config.SmsConfig;
import com.drstrong.health.cure.entity.ConsultReservationInfo;
import com.drstrong.health.cure.entity.RoomAttendeeLog;
import com.drstrong.health.cure.entity.VideoMeetingRoom;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.plus.DoctorFeignPlus;
import com.drstrong.health.cure.plus.PatientFeignPlus;
import com.drstrong.health.cure.plus.ThirdPartyFeignPlus;
import com.drstrong.health.cure.service.IConsultReservationInfoService;
import com.drstrong.health.cure.service.IRoomAttendeeLogService;
import com.drstrong.health.cure.service.IVideoMeetingRoomService;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.third.party.model.meeting.tencent.request.QueryRoomMemberRequest;
import com.drstrong.health.third.party.model.meeting.tencent.response.RoomMemberInfoResponse;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 处理短信mq
 *
 * @author lx
 * @date 2021/12/30 15:28
 */
@Slf4j
@Service
public class SmsMqHandler {

    /**
     * 短信消息mq主题
     */
    public static final String SMS_TOPIC = "top_message_sms";
    /**
     * 短信消息mq Tag
     */
    public static final String SMS_TAG = "tag_message_sms";
    /**
     * 短信消息mq消费组
     */
    public static final String SMS_CONSUMER_GROUP = "message-send-sms-consumer";
    /**
     * 短信模板id：患者发起诊费问诊（付费）提醒医生待接诊   原10050 现调整为 10064
     */
    public static final String PATIENT_START_CONSULT_TEMPLATE_ID = "10064";

    /**
     * 短信模板id：医生接诊，提醒患者  原10049 现调整为 10066  更换为10082
     */
    public static final String DOCTOR_ACCEPT_CONSULT_TEMPLATE_ID = "10082";

    public static final DateTimeFormatter FORMATTER_NO_SECOND = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Autowired
    UserHandler userHandler;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Resource
    private SmsConfig smsConfig;

    @Resource
    private IConsultReservationInfoService consultReservationInfoService;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private IVideoMeetingRoomService videoMeetingRoomService;

    @Resource
    private IRoomAttendeeLogService roomAttendeeLogService;

    @Resource
    private ThirdPartyFeignPlus thirdPartyFeignPlus;

    @Value("${health.cure.rocketmq.topic.message-sms-topic}")
    private String messageSmsTopic;

//    DOCTOR_ACCEPT_CONSULT_TEMPLATE_ID
    /**
     * 手机号:模板ID:医生医院:医生姓名 医生接诊短信
     */
    @Value("${doctor.accept.consult.sms.link:%s:%s:%s:%s:?p=6&source=%s&redirect=%s&ucDoctorId=%s&groupType=%s}")
    private String doctorAcceptConsultSmsLink;

    /**
     * 患者发起诊费问诊（付费）提醒医生待接诊
     *
     * @param ucDoctorId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/29 15:25
     */
    public void patientStartConsultToDoctor(Long ucDoctorId, Long consultId, Long ucPatientId) {
        PatientVO patientVO = userHandler.getPatientInfoByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
        if (doctorVO == null) {
            log.error("患者发起诊费问诊（付费）,提醒医生待接诊,不存在该医生,ucDoctorId=[{}] consultId=[{}]", ucDoctorId, consultId);
            return;
        }
        String phone = doctorVO.getPhone();
        if (StringUtils.isEmpty(phone)) {
            log.error("患者发起诊费问诊（付费）,提醒医生待接诊,医生手机为空,ucDoctorId=[{}] consultId=[{}]", ucDoctorId, consultId);
            return;
        }
        if (patientVO == null) {
            log.error("患者发起诊费问诊（付费）,提醒医生待接诊,不存在该患者,ucPatientId=[{}] consultId=[{}]", ucPatientId, consultId);
            return;
        }
        String patientName =  org.apache.commons.lang3.StringUtils.isEmpty(patientVO.getName()) ? patientVO.getUcUserId() + "" : patientVO.getName();
        BaseMessage msg = getSmsBaseMqMsgInstance(phone, PATIENT_START_CONSULT_TEMPLATE_ID, null, patientName, null, null);
        log.info("患者发起诊费问诊（付费）,提醒医生待接诊,ucDoctorId=[{}] consultId=[{} 发送mq内容:{}", ucDoctorId, consultId, msg);
//        mqMessageHandler.sendMsg(SMS_TOPIC, SMS_TAG, msg);
        mqMessageHandler.sendMsg(messageSmsTopic, SMS_TAG, msg);
    }

    /**
     * 医生接诊，提醒患者
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/29 15:25
     */
    public void doctorAcceptConsultToPatient(Long ucDoctorId, Long ucPatientId, Long consultId) {
        PatientVO patientVO = userHandler.getPatientInfoByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
        if (patientVO == null) {
            log.error("医生接诊,提醒患者,不存在该患者,ucPatientId=[{}] consultId=[{}]", ucPatientId, consultId);
            return;
        }
        String phone = patientVO.getPhone();
        if (StringUtils.isEmpty(phone)) {
            log.error("医生接诊,提醒患者,患者手机为空,ucPatientId=[{}] consultId=[{}]", ucPatientId, consultId);
            return;
        }
        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
        if (doctorVO == null) {
            log.error("医生接诊,提醒患者,不存在该医生,ucDoctorId=[{}] consultId=[{}]", ucDoctorId, consultId);
            return;
        }
        BaseMessage msg = getSmsBaseMqMsgInstance(phone, DOCTOR_ACCEPT_CONSULT_TEMPLATE_ID, doctorVO.getName(), null, doctorVO.getHospitalName(), doctorVO.getUcUserId());
        log.info("医生接诊，提醒患者,ucPatientId=[{}] consultId=[{} 发送mq内容:{}", ucPatientId, consultId, msg);
//        mqMessageHandler.sendMsg(SMS_TOPIC, SMS_TAG, msg);
        mqMessageHandler.sendMsg(messageSmsTopic, SMS_TAG, msg);
    }


    /**
     * 获取mq消息实体
     *
     * @param phone      手机号
     * @param templateId 短信消息模板id
     * @param doctorName       医生姓名
     * @param patientName       患者姓名
     * @return {@link BaseMessage}
     * @author lx
     * @date 2021/12/30 16:48
     */
    public BaseMessage getSmsBaseMqMsgInstance(String phone, String templateId, String doctorName, String patientName, String hospitalName, Long ucDoctorId) {
        BaseMessage baseMessage = new BaseMessage();
        String content = "";
        if (org.apache.commons.lang3.StringUtils.isNotBlank(patientName)) {
            content = String.format("%s:%s:%s", phone, templateId, patientName);
        } else {
            content = String.format(doctorAcceptConsultSmsLink,
                    phone,
                    SmsConstant.DOCTOR_CONSULT_NOTICE,
                    hospitalName,
                    doctorName,
                    UcUserSourceEnum.DOCTOR_CONSULT_SMS_LINK.getValue(),
                    5,
                    ucDoctorId,
                    0);
        }
        baseMessage.setContent(content);
        baseMessage.setMessageId(IdWorker.get32UUID());
        return baseMessage;
    }


    /**
     * 发送患者申请电话/视频咨询通知短信
     * 手机号:模板ID:参数1医生姓名:参数2患者姓名:参数3咨询类别:参数4咨询时间:参数5短链接
     */
    public void sendPatientApplyConsultReservationNotice(Integer consultType, Long consultId) {
        try {
            log.info("患者申请电话/视频咨询通知发送短信入参, consultId:{}", consultId);
            if (ObjectUtil.isNull(consultId)) {
                log.error("患者申请电话/视频咨询通知发送短信,参数错误, consultId:{}", consultId);
                return;
            }
            // 查询电话咨询/视频咨询信息
            ConsultReservationInfo consultReservationInfo = consultReservationInfoService.getByConsultId(consultId);
            if (ObjectUtil.isNull(consultReservationInfo)) {
                log.error("患者申请电话/视频咨询通知发送短信,不存在该电话咨询/视频咨询, consultId:{}", consultId);
                return;
            }
            Long ucDoctorId = consultReservationInfo.getUcDoctorId();
            DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(ucDoctorId);
            if (ObjectUtil.isNull(doctorVO)) {
                log.error("患者申请电话/视频咨询通知发送短信,不存在该医生, ucDoctorId:{}", ucDoctorId);
                return;
            }
            String doctorPhone = doctorVO.getPhone();
            String doctorName = doctorVO.getName();

            // 计算咨询时间
            String expectedTime = formatExpectedTimeEnhanced(consultReservationInfo.getExpectedStartTime(), consultReservationInfo.getExpectedEndTime());
            if (StrUtil.isEmpty(expectedTime)) {
                log.error("患者申请电话/视频咨询通知发送短信,咨询时间错误, consultId:{}", consultId);
                return;
            }

            // 就诊人姓名
            String patientName = consultReservationInfo.getPatientName();
            String smsLink = String.format(smsConfig.getSmsPatientApplyConsultReservationNoticeLink(),
                    doctorPhone, // 手机号
                    SmsConstant.PATIENT_APPLY_CONSULT_RESERVATION_NOTICE_NEW, // 模板ID
                    doctorName, // 医生姓名
                    patientName, // 患者姓名
                    ConsultTypeEnum.getNewDescByValue(consultType), // 咨询类别
                    SmsCommonUtil.encodeParam(expectedTime), // 咨询时间
                    // 来源信息
                    ObjectUtil.equals(ConsultTypeEnum.PHONE_CONSULT.getValue(), consultType) ? UcUserSourceEnum.PATIENT_APPLY_PHONE_CONSULT_RESERVATION_NOTICE.getValue()
                            : ObjectUtil.equals(ConsultTypeEnum.AUDIO_VIDEO.getValue(), consultType) ? UcUserSourceEnum.PATIENT_APPLY_VIDEO_CONSULT_RESERVATION_NOTICE.getValue()
                            // 兜底记录为自主注册
                            : UcUserSourceEnum.SELF_REGISTRATION.getValue(),
                    consultId); // 问诊ID
            BaseMessage baseMessage = new BaseMessage();
            baseMessage.setContent(smsLink);
            baseMessage.setMessageId(IdWorker.get32UUID());
            mqMessageHandler.sendMsg(SMS_TOPIC, SMS_TAG, baseMessage);
        } catch (Exception e) {
            log.error("患者申请电话/视频咨询通知发送短信异常, consultId:{}", consultId, e);
        }
    }

    /**
     * 电话/视频咨询时间已确认（第一次）
     * 手机号:模板ID:参数1医生姓名:参数2咨询类别:参数3确认时间:参数4施强手机号95148:参数5短链接
     */
    public void sendConsultReservationTimeConfirmNotice(ConsultReservationInfo reservationInfo, Integer consultType) {
        log.info("电话/视频咨询时间已确认（第一次）, consultId:{}", reservationInfo.getConsultId());
        try {
            if (ObjectUtil.isNull(reservationInfo)) {
                log.error("电话/视频咨询时间已确认（第一次）,不存在该咨询, consultId:{}", reservationInfo.getConsultId());
                return;
            }
            Long ucDoctorId = reservationInfo.getUcDoctorId();
            DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(ucDoctorId);
            if (ObjectUtil.isNull(doctorVO)) {
                log.error("电话/视频咨询时间已确认（第一次）,不存在该医生, ucDoctorId:{}", ucDoctorId);
                return;
            }
            String doctorName = doctorVO.getName();

            // 咨询设置的就诊人手机号
            String patientPhone = reservationInfo.getPatientPhone();

            LocalDateTime confirmTime = reservationInfo.getConfirmTime();
            if (ObjectUtil.isNull(confirmTime)) {
                log.error("电话/视频咨询时间已确认（第一次）,确认咨询时间错误, consultId:{}", reservationInfo.getConsultId());
                return;
            }

            String smsLink = "";
            if (ObjectUtil.equals(ConsultTypeEnum.PHONE_CONSULT.getValue(), consultType)) {
                smsLink = String.format(smsConfig.getSmsPatientConsultReservationTimeConfirmNoticeLink(),
                        patientPhone, // 手机号
                        SmsConstant.CONSULT_RESERVATION_TIME_CONFIRM_NOTICE, // 模板ID
                        doctorName, // 医生姓名
                        ConsultTypeEnum.getNewDescByValue(consultType), // 咨询类别
                        SmsCommonUtil.encodeParam(confirmTime.format(FORMATTER_NO_SECOND)), // 确认时间
                        patientFeignPlus.getCustomerPhone(), // 95148 统一配置客服手机号码
                        String.format(smsConfig.getSmsPatientConsultReservationOrderDetailUrl(), UcUserSourceEnum.PHONE_CONSULT_RESERVATION_TIME_CONFIRM_NOTICE.getValue(), reservationInfo.getConsultId().toString(), consultType, doctorVO.getUcUserId())); // 咨询详情链接
            } else if (ObjectUtil.equals(ConsultTypeEnum.AUDIO_VIDEO.getValue(), consultType)) {
                smsLink = String.format(smsConfig.getSmsPatientVideoConsultReservationTimeConfirmNoticeLink(),
                        patientPhone, // 手机号
                        SmsConstant.VIDEO_CONSULT_RESERVATION_TIME_CONFIRM_NOTICE, // 模板ID
                        doctorName, // 医生姓名
                        SmsCommonUtil.encodeParam(confirmTime.format(FORMATTER_NO_SECOND)), // 确认时间
                        5, // 预约时间开始前几分钟
                        String.format(smsConfig.getSmsPatientConsultReservationOrderDetailUrl(), UcUserSourceEnum.VIDEO_CONSULT_RESERVATION_TIME_CONFIRM_NOTICE.getValue(), reservationInfo.getConsultId().toString(), consultType, doctorVO.getUcUserId())); // 咨询详情链接
            } else {
                log.error("电话/视频咨询时间已确认（第一次）,咨询类别错误, consultId:{}", reservationInfo.getConsultId());
                return;
            }

            BaseMessage baseMessage = new BaseMessage();
            baseMessage.setContent(smsLink);
            baseMessage.setMessageId(IdWorker.get32UUID());
            mqMessageHandler.sendMsg(SMS_TOPIC, SMS_TAG, baseMessage);
        } catch (Exception e) {
            log.error("电话/视频咨询时间已确认（第一次）发送短信异常, consultId:{}", reservationInfo.getConsultId(), e);
        }
    }

    /**
     * 电话/视频咨询时间已调整
     */
    public void sendConsultReservationTimeAdjustNotice(ConsultReservationInfo reservationInfo, Integer consultType) {
        log.info("电话/视频咨询时间已调整, consultId:{}", reservationInfo.getConsultId());
        try {
            if (ObjectUtil.isNull(reservationInfo)) {
                log.error("电话/视频咨询时间已调整,不存在该咨询, consultId:{}", reservationInfo.getConsultId());
                return;
            }
            Long ucDoctorId = reservationInfo.getUcDoctorId();
            DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(ucDoctorId);
            if (ObjectUtil.isNull(doctorVO)) {
                log.error("电话/视频咨询时间已调整,不存在该医生, ucDoctorId:{}", ucDoctorId);
                return;
            }
            String doctorName = doctorVO.getName();

            // 咨询设置的就诊人手机号
            String patientPhone = reservationInfo.getPatientPhone();

            LocalDateTime confirmTime = reservationInfo.getConfirmTime();
            if (ObjectUtil.isNull(confirmTime)) {
                log.error("电话/视频咨询时间已调整,确认咨询时间错误, consultId:{}", reservationInfo.getConsultId());
                return;
            }

            String smsLink = "";
            if (ObjectUtil.equals(ConsultTypeEnum.PHONE_CONSULT.getValue(), consultType)) {
                smsLink = String.format(smsConfig.getSmsPatientConsultReservationTimeAdjustNoticeLink(),
                        patientPhone, // 手机号
                        SmsConstant.CONSULT_RESERVATION_TIME_ADJUST_NOTICE, // 模板ID
                        doctorName, // 医生姓名
                        ConsultTypeEnum.getNewDescByValue(consultType), // 咨询类别
                        SmsCommonUtil.encodeParam(confirmTime.format(FORMATTER_NO_SECOND)), // 确认时间
                        patientFeignPlus.getCustomerPhone(), // 95148 统一配置客服手机号码
                        String.format(smsConfig.getSmsPatientConsultReservationOrderDetailUrl(), UcUserSourceEnum.PHONE_CONSULT_RESERVATION_TIME_ADJUST_NOTICE.getValue(), reservationInfo.getConsultId().toString(), consultType, doctorVO.getUcUserId())); // 咨询详情链接
            } else if (ObjectUtil.equals(ConsultTypeEnum.AUDIO_VIDEO.getValue(), consultType)) {
                smsLink = String.format(smsConfig.getSmsPatientVideoConsultReservationTimeAdjustNoticeLink(),
                        patientPhone, // 手机号
                        SmsConstant.VIDEO_CONSULT_RESERVATION_TIME_ADJUST_NOTICE, // 模板ID
                        doctorName, // 医生姓名
                        SmsCommonUtil.encodeParam(confirmTime.format(FORMATTER_NO_SECOND)), // 确认时间
                        5, // 预约时间开始前几分钟
                        String.format(smsConfig.getSmsPatientConsultReservationOrderDetailUrl(), UcUserSourceEnum.VIDEO_CONSULT_RESERVATION_TIME_ADJUST_NOTICE.getValue(), reservationInfo.getConsultId().toString(), consultType, doctorVO.getUcUserId())); // 咨询详情链接
            } else {
                log.error("电话/视频咨询时间已调整,咨询类别错误, consultId:{}", reservationInfo.getConsultId());
                return;
            }
            BaseMessage baseMessage = new BaseMessage();
            baseMessage.setContent(smsLink);
            baseMessage.setMessageId(IdWorker.get32UUID());
            mqMessageHandler.sendMsg(SMS_TOPIC, SMS_TAG, baseMessage);
        } catch (Exception e) {
            log.error("电话/视频咨询时间已调整发送短信异常, consultId:{}", reservationInfo.getConsultId(), e);
        }
    }

    /**
     * 电话/视频咨询时间延迟提醒（医生+患者）
     */
    public void sendConsultReservationTimeDelaySms(ConsultReservationInfo reservationInfo, Integer consultType) {
        log.info("电话/视频咨询时间延迟最后5分钟提醒（医生+患者）, consultId:{}", reservationInfo.getConsultId());
        try {
            if (ObjectUtil.isNull(reservationInfo)) {
                log.error("电话/视频咨询时间延迟最后5分钟提醒（医生+患者）,不存在该咨询, consultId:{}", reservationInfo.getConsultId());
                return;
            }

            Long ucDoctorId = reservationInfo.getUcDoctorId();
            DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(ucDoctorId);
            if (ObjectUtil.isNull(doctorVO)) {
                log.error("电话/视频咨询时间延迟最后5分钟提醒（医生+患者）,不存在该医生, ucDoctorId:{}", ucDoctorId);
                return;
            }

            String doctorPhone = doctorVO.getPhone();
            String doctorName = doctorVO.getName();

            // 咨询设置的就诊人手机号
            String patientPhone = reservationInfo.getPatientPhone();
            // 咨询设置的就诊人姓名
            String patientName = reservationInfo.getPatientName();

            // 获取延迟提醒配置（秒数）
            Long smsPatientConsultReservationTimeNoticeSeconds = smsConfig.getSmsConsultReservationTimeNoticeSeconds();

            // 秒转换为分钟
            long noticeMinutes = TimeUnit.SECONDS.toMinutes(smsPatientConsultReservationTimeNoticeSeconds);

            // 计算当前时间与预约时间的差值
            LocalDateTime reservationTime = reservationInfo.getConfirmTime();
            LocalDateTime now = LocalDateTime.now();
            Duration duration = Duration.between(now, reservationTime);
            long minutesUntilReservation = duration.toMinutes();

            // 根据当前时间与预约时间的差值设置提醒文本
            String timeNoticeText;
            if (minutesUntilReservation <= smsConfig.getSmsConsultReservationMinTime()) {
                timeNoticeText = "即将开始";
            } else {
                timeNoticeText = "在" + smsConfig.getSmsConsultReservationMinTime() + "分钟后开始";
            }

            // 计算实际延迟发送时间（预约时间前N分钟发送）
            long delaySeconds = calculateDelaySeconds(reservationTime, smsPatientConsultReservationTimeNoticeSeconds);

            log.info("咨询延迟提醒配置 - 当前时间: {}, 预约时间: {}, 距离预约还有: {}分钟, 提醒提前: {}分钟, 实际延迟: {}秒, 提醒文本: {}",
                    now, reservationTime, minutesUntilReservation, noticeMinutes, delaySeconds, timeNoticeText);

            // 给患者发送
            String patientSmsLink = "";
            if (ObjectUtil.equals(ConsultTypeEnum.PHONE_CONSULT.getValue(), consultType)) {
                patientSmsLink = String.format(smsConfig.getSmsConsultReservationPatientNoticeLink(),
                        patientPhone, // 手机号
                        SmsConstant.CONSULT_RESERVATION_TIME_PATIENT_NOTICE, // 模板ID
                        doctorName, // 医生姓名
                        ConsultTypeEnum.getNewDescByValue(consultType), // 咨询类别
                        timeNoticeText, // 根据时间差值动态设置的提醒文本
                        patientFeignPlus.getCustomerPhone(),
                        reservationInfo.getConsultId().toString()); // 业务ID
            } else if (ObjectUtil.equals(ConsultTypeEnum.AUDIO_VIDEO.getValue(), consultType)) {
                // 查询视频诊室
                VideoMeetingRoom videoMeetingRoom = videoMeetingRoomService.getByBizIdAndBizType(String.valueOf(reservationInfo.getConsultId()), MeetingRoomBizTypeEnum.VIDEO_CONSULT.getType());
                if (ObjectUtil.isNull(videoMeetingRoom)) {
                    log.error("视频咨询延迟提醒发送短信异常,不存在该视频诊室, consultId:{}", reservationInfo.getConsultId());
                    throw new BusinessException("视频咨询延迟提醒发送短信异常,不存在该视频诊室");
                }

                patientSmsLink = String.format(smsConfig.getSmsConsultReservationPatientNoticeLink(),
                        patientPhone, // 手机号
                        SmsConstant.VIDEO_CONSULT_RESERVATION_TIME_PATIENT_NOTICE, // 模板ID
                        doctorName, // 医生姓名
                        ConsultTypeEnum.getNewDescByValue(consultType), // 咨询类别
                        timeNoticeText, // 根据时间差值动态设置的提醒文本
                        String.format(smsConfig.getSmsPatientConsultReservationOrderDetailUrl(), UcUserSourceEnum.VIDEO_CONSULT_RESERVATION_TIME_PATIENT_NOTICE.getValue(), reservationInfo.getConsultId().toString(), consultType, doctorVO.getUcUserId()), // 咨询详情链接
                        reservationInfo.getConsultId()); // 业务ID
            } else {
                log.error("电话/视频咨询时间延迟最后5分钟提醒（医生+患者）,咨询类别错误, consultId:{}", reservationInfo.getConsultId());
                return;
            }

            BaseMessage patientMessage = new BaseMessage();
            patientMessage.setContent(patientSmsLink);
            patientMessage.setMessageId(IdWorker.get32UUID());

            // 延迟发送
            mqMessageHandler.sendSelfDefineDelayMsg(SMS_TOPIC, SMS_TAG, delaySeconds, patientMessage);
            log.info("患者延迟提醒短信已发送, 手机号: {}, 延迟: {}秒, 提醒文本: {}", patientPhone, delaySeconds + 3, timeNoticeText);

            // 给医生发送
            String doctorSmsLink = "";

            if (ObjectUtil.equals(ConsultTypeEnum.PHONE_CONSULT.getValue(), consultType)) {
                doctorSmsLink = String.format(smsConfig.getSmsConsultReservationDoctorNoticeLink(),
                        doctorPhone, // 手机号
                        SmsConstant.CONSULT_RESERVATION_TIME_DOCTOR_NOTICE_NEW, // 模板ID
                        patientName, // 患者姓名
                        ConsultTypeEnum.getNewDescByValue(consultType) + timeNoticeText, // 咨询类别 + 根据时间差值动态设置的提醒文本
                        "拨打电话给患者",
                        "去拨打",
                        UcUserSourceEnum.PHONE_CONSULT_RESERVATION_TIME_DOCTOR_NOTICE.getValue(),
                        reservationInfo.getConsultId().toString()); // 业务ID
            } else if (ObjectUtil.equals(ConsultTypeEnum.AUDIO_VIDEO.getValue(), consultType)) {
                doctorSmsLink = String.format(smsConfig.getSmsConsultReservationDoctorNoticeLink(),
                        doctorPhone, // 手机号
                        SmsConstant.CONSULT_RESERVATION_TIME_DOCTOR_NOTICE_NEW, // 模板ID
                        patientName, // 患者姓名
                        ConsultTypeEnum.getNewDescByValue(consultType) + timeNoticeText, // 咨询类别 + 根据时间差值动态设置的提醒文本
                        "发视频给患者",
                        "去发起",
                        UcUserSourceEnum.VIDEO_CONSULT_RESERVATION_TIME_DOCTOR_NOTICE.getValue(),
                        reservationInfo.getConsultId().toString()); // 业务ID
            } else {
                log.error("电话/视频咨询时间延迟最后5分钟提醒（医生+患者）,咨询类别错误, consultId:{}", reservationInfo.getConsultId());
                return;
            }

            BaseMessage doctorMessage = new BaseMessage();
            doctorMessage.setContent(doctorSmsLink);
            doctorMessage.setMessageId(IdWorker.get32UUID());

            // 延迟发送
            mqMessageHandler.sendSelfDefineDelayMsg(SMS_TOPIC, SMS_TAG, delaySeconds, doctorMessage);
            log.info("医生延迟提醒短信已发送, 手机号: {}, 延迟: {}秒, 提醒文本: {}", doctorPhone, delaySeconds + 3, timeNoticeText);

        } catch (Exception e) {
            log.error("电话/视频咨询时间延迟最后5分钟提醒（医生+患者）发送短信异常, consultId:{}", reservationInfo.getConsultId(), e);
        }
    }

    /**
     * 计算实际延迟发送的秒数（LocalDateTime版本）
     * @param reservationTime 预约时间
     * @param noticeSeconds 提前提醒的秒数
     * @return 实际延迟秒数
     */
    private long calculateDelaySeconds(LocalDateTime reservationTime, long noticeSeconds) {
        if (reservationTime == null) {
            log.warn("预约时间为空，使用配置的延迟秒数: {}", noticeSeconds);
            return noticeSeconds;
        }

        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();

        // 计算应该在什么时间发送（预约时间 - 提前量）
        LocalDateTime scheduledSendTime = reservationTime.minusSeconds(noticeSeconds);

        // 计算延迟时间（如果已经过了发送时间，立即发送）
        long delaySeconds = Duration.between(now, scheduledSendTime).getSeconds();

        if (delaySeconds < 0) {
            log.warn("计算出的延迟时间为负数({}秒)，立即发送", delaySeconds);
            return 0L;
        }

        return delaySeconds;
    }

    /**
     * 时间格式化方法
     * 支持处理不同日期的情况
     */
    public static String formatExpectedTimeEnhanced(LocalDateTime expectedStartTime, LocalDateTime expectedEndTime) {
        if (expectedStartTime == null || expectedEndTime == null) {
            throw new IllegalArgumentException("开始时间和结束时间不能为空");
        }

        // 判断是否为同一天
        boolean isSameDay = expectedStartTime.toLocalDate().equals(expectedEndTime.toLocalDate());

        // 获取日期描述
        String dateDescription = getDateDescription(expectedStartTime);

        // 获取时间段描述
        String timePeriod = getTimePeriod(expectedStartTime.getHour());

        // 格式化时间
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        String startTimeStr = expectedStartTime.format(timeFormatter);
        String endTimeStr = expectedEndTime.format(timeFormatter);

        if (isSameDay) {
            return dateDescription + " " + timePeriod + " " + startTimeStr + "-" + endTimeStr;
        } else {
            // 如果不是同一天，显示完整日期信息
            String endDateDescription = getDateDescription(expectedEndTime);
            String endTimePeriod = getTimePeriod(expectedEndTime.getHour());
            return dateDescription + " " + timePeriod + " " + startTimeStr + " - " +
                    endDateDescription + " " + endTimePeriod + " " + endTimeStr;
        }
    }

    /**
     * 获取日期描述（今天/明天/后天/具体日期）
     */
    private static String getDateDescription(LocalDateTime dateTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusDays(1);
        LocalDateTime dayAfterTomorrow = now.plusDays(2);

        if (dateTime.toLocalDate().equals(now.toLocalDate())) {
            return "今天";
        } else if (dateTime.toLocalDate().equals(tomorrow.toLocalDate())) {
            return "明天";
        } else if (dateTime.toLocalDate().equals(dayAfterTomorrow.toLocalDate())) {
            return "后天";
        } else {
            // 超过后天显示具体日期
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM月dd日");
            return dateTime.format(dateFormatter);
        }
    }

    /**
     * 根据小时获取时间段描述（上午/下午）
     */
    private static String getTimePeriod(int hour) {
        if (hour < 12) {
            return "上午";
        } else {
            return "下午";
        }
    }

    public void sendSmsToLastMinuteReservation(ConsultReservationInfoResponse consultReservationInfoResponse, Integer consultType) {
        try {
            log.info("电话咨询还剩下最后一分钟，发送短信，入参consultReservationInfoResponse:{}", consultReservationInfoResponse);
            if (ObjectUtil.isNull(consultReservationInfoResponse)) {
                log.error("电话咨询还剩下最后一分钟，发送短信，入参consultReservationInfoResponse不能为空");
                return;
            }
            // 患者信息
            String patientPhone = consultReservationInfoResponse.getPatientPhone();
            String patientName = consultReservationInfoResponse.getPatientName();
            if (StrUtil.isEmpty(patientPhone) || StrUtil.isEmpty(patientName)) {
                log.error("电话咨询还剩下最后一分钟，发送短信，入参 patientPhone 或者 patientName 不能为空");
                return;
            }
            // 医生信息
            Long ucDoctorId = consultReservationInfoResponse.getUcDoctorId();
            DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(ucDoctorId);
            if (ObjectUtil.isNull(doctorVO)) {
                log.error("电话咨询还剩下最后一分钟，发送短信，查询医生信息失败，ucDoctorId:{}", ucDoctorId);
                return;
            }
            String doctorName = doctorVO.getName();
            String doctorPhone = doctorVO.getPhone();
            if (StrUtil.isEmpty(doctorName) || StrUtil.isEmpty(doctorPhone)) {
                log.error("电话咨询还剩下最后一分钟，发送短信，医生信息有误，doctorName:{}，doctorPhone:{}", doctorName, doctorPhone);
                return;
            }

            // 发送最后一分钟短信提醒给患者
            String patientSmsLink = String.format(smsConfig.getSmsConsultReservationPatientLastTimeNoticeLink(),
                    patientPhone, // 患者手机号
                    SmsConstant.CONSULT_RESERVATION_TIME_LAST_MINUTE_PATIENT_NOTICE, // 模板ID
                    doctorName, // 医生姓名
                    ConsultTypeEnum.getNewDescByValue(consultType), // 咨询类别
                    "还剩最后" + smsConfig.getSmsConsultReservationLastMinute() + "分钟",
                    smsConfig.getSmsConsultReservationLastMinute() + "分钟后电话将自动挂断");

            BaseMessage patientMessage = new BaseMessage();
            patientMessage.setContent(patientSmsLink);
            patientMessage.setMessageId(IdWorker.get32UUID());

            // 即时发送
            mqMessageHandler.sendMsg(SMS_TOPIC, SMS_TAG, patientMessage);
            log.info("电话咨询还剩下1分钟，患者提醒短信已发送, 手机号: {}, 提醒文本: {}", patientPhone, patientSmsLink);

            // 发送最后一分钟短信提醒给医生
            String doctorSmsLink = String.format(smsConfig.getSmsConsultReservationDoctorLastTimeNoticeLink(),
                    doctorPhone, // 医生手机号
                    SmsConstant.CONSULT_RESERVATION_TIME_LAST_MINUTE_DOCTOR_NOTICE, // 模板ID
                    patientName, // 患者姓名
                    ConsultTypeEnum.getNewDescByValue(consultType), // 咨询类别
                    "还剩最后" + smsConfig.getSmsConsultReservationLastMinute() + "分钟",
                    smsConfig.getSmsConsultReservationLastMinute() + "分钟后电话将自动挂断");

            BaseMessage doctorMessage = new BaseMessage();
            doctorMessage.setContent(doctorSmsLink);
            doctorMessage.setMessageId(IdWorker.get32UUID());

            // 即时发送
            mqMessageHandler.sendMsg(SMS_TOPIC, SMS_TAG, doctorMessage);
            log.info("电话咨询还剩下1分钟，医生提醒短信已发送, 手机号: {},提醒文本: {}", doctorPhone, doctorSmsLink);

        } catch (Exception e) {
            log.error("电话咨询还剩下1分钟，发送短信异常", e);
        }
    }

    /**
     * 患者视频会议开始提醒（医生首次进入，患者未进入）
     *
     * @param consultId
     * @param roomId
     */
    public void sendVideoMeetingPatientNotice(Long consultId, String roomId, ConsultReservationInfo consultReservationInfo, Integer consultType) {
        log.info("患者视频会议开始提醒（医生首次进入，患者未进入）, consultId:{}, roomId:{}", consultId, roomId);
        if (ObjectUtil.isNull(consultId)) {
            log.error("患者视频会议开始提醒（医生首次进入，患者未进入）, consultId不能为空，异常情况不发送短信");
            return;
        }

        if (StrUtil.isEmpty(roomId)) {
            log.error("患者视频会议开始提醒（医生首次进入，患者未进入）, roomId不能为空，异常情况不发送短信");
            return;
        }

        if (ObjectUtil.isNull(consultReservationInfo)) {
            log.error("患者视频会议开始提醒（医生首次进入，患者未进入）, 咨询记录不存在，异常情况不发送短信, consultId:{}", consultId);
            return;
        }

        // 咨询已通话，不进行发送
        if (ConsultReservationInfo.IN_PROGRESS.equals(consultReservationInfo.getCommunicationStatus())) {
            log.info("患者视频会议开始提醒（医生首次进入，患者未进入）, 咨询已通话状态，不发送短信, consultId:{}", consultId);
            return;
        }

        Long ucDoctorId = consultReservationInfo.getUcDoctorId();
        DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(ucDoctorId);
        if (ObjectUtil.isNull(doctorVO)) {
            log.error("患者视频会议开始提醒（医生首次进入，患者未进入）, 医生信息不存在，异常情况不发送短信, ucDoctorId:{}", ucDoctorId);
            return;
        }

        // 医生是首次进入（只有一条医生进入的记录），并且患者当时还未进入（群成员只有1个医生）
        List<RoomAttendeeLog> roomAttendeeLogList = roomAttendeeLogService.queryRoomAttendeeLogListByRoomId(roomId);
        if (CollectionUtil.isEmpty(roomAttendeeLogList)) {
            log.error("患者视频会议开始提醒（医生首次进入，患者未进入）, 查询不到会议进出记录，，异常情况不发送短信, consultId:{}, roomId:{}", consultId, roomId);
            return;
        }

        // 医生的相关进出日志
        List<RoomAttendeeLog> doctorAttendeeLogList = roomAttendeeLogList.stream().filter(r -> ObjectUtil.equals(ucDoctorId, r.getUserAccount())).collect(Collectors.toList());
        // 判断医生是否第一次进入
        if (doctorAttendeeLogList.size() > 1) {
            log.info("患者视频会议开始提醒（医生首次进入，患者未进入）, 医生已进入过, 不发送短信, consultId:{}, roomId:{}", consultId, roomId);
            return;
        }

        // 判断群里是否只有1个人
        RoomMemberInfoResponse roomMemberList = thirdPartyFeignPlus.getRoomMemberList(QueryRoomMemberRequest.builder().RoomId(roomId).build());
        if (ObjectUtil.isNull(roomMemberList) || CollectionUtil.isEmpty(roomMemberList.getMemberList()) || roomMemberList.getMemberList().size() > 1) {
            // 服务异常 / 群成员为空 / 群成员数量 > 1
            log.info("患者视频会议开始提醒（医生首次进入，患者未进入）, 群成员数量 > 1, 不发送短信, consultId:{}, roomId:{}", consultId, roomId);
            return;
        }

        // 判断群里的成员是否是医生
        log.info("患者视频会议开始提醒（医生首次进入，患者未进入）, 群成员列表:{}, 医生UcId:{}", JSONObject.toJSONString(roomMemberList.getMemberList()), ucDoctorId);
        if (roomMemberList.getMemberList().stream().anyMatch(r -> !StrUtil.equals(String.valueOf(ucDoctorId), r.getMember_Account()))) {
            log.info("患者视频会议开始提醒（医生首次进入，患者未进入）, 群成员不是医生, 不发送短信, consultId:{}, roomId:{}", consultId, roomId);
            return;
        }
        // 医生是首次进入且群里只有医生，患者未进入，发送短信

        String doctorName = doctorVO.getName();
        String patientPhone = consultReservationInfo.getPatientPhone();

        String smsLink = String.format(smsConfig.getSmsConsultReservationDoctorFirstEnterVideoRoomNoticeLink(),
                patientPhone, // 手机号
                SmsConstant.VIDEO_CONSULT_START_NOTICE, // 模板ID
                doctorName, // 医生姓名
                ConsultTypeEnum.AUDIO_VIDEO.getNewDesc(), // 咨询类别
                String.format(smsConfig.getSmsPatientConsultReservationOrderDetailUrl(), UcUserSourceEnum.VIDEO_CONSULT_START_NOTICE.getValue(), consultReservationInfo.getConsultId().toString(), consultType, consultReservationInfo.getUcDoctorId()));

        BaseMessage baseMessage = new BaseMessage();
        baseMessage.setContent(smsLink);
        baseMessage.setMessageId(IdWorker.get32UUID());

        mqMessageHandler.sendMsg(SMS_TOPIC, SMS_TAG, baseMessage);
        log.info("患者视频会议开始提醒（医生首次进入，患者未进入）, 手机号: {}, 提醒文本: {}", patientPhone, smsLink);
    }
}
