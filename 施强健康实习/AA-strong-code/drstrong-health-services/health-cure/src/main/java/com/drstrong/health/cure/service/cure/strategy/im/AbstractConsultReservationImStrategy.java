package com.drstrong.health.cure.service.cure.strategy.im;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.im.ConsultReservationInfoMessage;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.cure.dto.ConsultReservationMessageRequest;
import com.drstrong.health.cure.entity.ConsultReservationInfo;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.plus.DoctorFeignPlus;
import com.drstrong.health.cure.plus.ImServicePlus;
import com.drstrong.health.cure.plus.PatientFeignPlus;
import com.drstrong.health.cure.properties.ConsultReservationProperties;
import com.drstrong.health.cure.service.cure.ConsultReservationImStrategy;
import com.drstrong.health.cure.util.ImMsgSettingUtil;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
public abstract class AbstractConsultReservationImStrategy implements ConsultReservationImStrategy {

    @Resource
    protected ImServicePlus imServicePlus;

    @Resource
    protected ImMsgSettingUtil imMsgSettingUtil;

    @Resource
    protected PatientFeignPlus patientFeignPlus;

    @Resource
    protected ConsultReservationProperties reservationProperties;

    @Resource
    protected DoctorFeignPlus doctorFeignPlus;

    protected List<ConsultReservationEventTypeEnum> getSupportedEvents() {
        return Collections.singletonList(getEventType(null));
    }

    @Override
    public void sendConsultReservationMessage(ConsultReservationMessageRequest request) {
        try {
            if (ObjectUtil.isNull(request)){
                throw new BusinessException("request为空不执行后续操作");
            }
            log.info("发送问诊咨询卡片im消息,request:{}", JSONUtil.toJsonStr(request));
            // 构建消息体
            CureConsult consult = request.getConsult();
            ConsultReservationInfo reservationInfo = request.getReservationInfo();
            ConsultReservationInfoMessage message = buildMessage(request);
            message.setEventType(getEventType(request).getValue());
            message.setEventTypeDesc(getEventType(request).getDescription());
            message.setFromUerId(request.getFromUserId());
            message.setFromUserType(Optional.ofNullable(request.getFromUserType()).map(UserTypeEnum::getValue).orElse(null));
            message.setUcDoctorId(consult.getDoctorId());
            message.setUcPatientId(consult.getPatientId());
            message.setConsultId(consult.getId());
            message.setConsultType(consult.getConsultType());
            message.setConsultReservationInfoId(reservationInfo.getId());
            message.setPatientName(reservationInfo.getPatientName());
            message.setPatientAge(StrUtil.toString(reservationInfo.getPatientAge()));
            message.setPatientGender(GenderEnum.getDescriptionByCode(reservationInfo.getPatientGender()));
            message.setConfirmTime(parseLocalDateTime(reservationInfo.getConfirmTime()));
            message.setExpectedStartTime(parseLocalDateTime(reservationInfo.getExpectedStartTime()));
            message.setExpectedEndTime(parseLocalDateTime(reservationInfo.getExpectedEndTime()));


            // 调用具体的发送接口
            sendToIm(message);

            log.info("【IM消息发送】事件类型={}，患者={}，医生={}，消息={}", getEventType(request), message.getUcPatientId(), message.getUcDoctorId(), JSONUtil.toJsonStr(message));
        } catch (Exception e) {
            log.error("发送咨询消息异常", e);
        }
    }

    /**
     * 子类实现：构建特定事件的消息体内容
     */
    protected abstract ConsultReservationInfoMessage buildMessage(ConsultReservationMessageRequest request);

    /**
     * 子类实现：返回当前策略对应的事件类型
     */
    protected abstract ConsultReservationEventTypeEnum getEventType(ConsultReservationMessageRequest request);


    protected String parseLocalDateTime(LocalDateTime localDateTime) {
        return DateUtil.format(localDateTime, "yyyy-MM-dd HH:mm:ss");
    }


    /**
     * 子类可覆盖：调用不同消息发送接口
     */
    protected void sendToIm(ConsultReservationInfoMessage message) {
        try {
            CustomMessageDTO customMessageDTO = new CustomMessageDTO();
            customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());

            // 发送人
            customMessageDTO.setFrom(message.getFromUerId());
            customMessageDTO.setFromType(UserTypeEnum.getByValue(message.getFromUserType()));

            // 获取群组 ID（医生 + 患者）
            CommonResponse<String> response = imServicePlus.getGroupId(message.getUcDoctorId(), message.getUcPatientId());
            customMessageDTO.setTo(response.getData());

            // 消息类型（固定为“咨询预约”）
            customMessageDTO.setMsgType(MsgTypeEnum.CONSULT_RESERVATION.getBusinessType());

            // 消息内容
            customMessageDTO.setData(BeanUtil.beanToMap(message));
            imServicePlus.sendCustomMessageWithGroup(customMessageDTO);
        } catch (Exception e) {
            log.error("【IM咨询预约消息发送失败】eventType={}, consultId={}, error={}", message.getEventType(), message.getConsultId(), e.getMessage(), e);
            throw new BusinessException("IM消息发送失败：" + e.getMessage());
        }
    }

    public void pushConfirmPhoneConsultWxMsg(Long ucDoctorId, Long ucPatientId, Long consultId, String content) {
        Map<String, Object> paramMap = new HashMap<>();
        DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(ucDoctorId);
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
        if (ObjectUtil.isNull(patientVO) || ObjectUtil.isNull(doctorVO)) {
            log.error("发送公众号消息患者信息不存在");
            return;
        }
        paramMap.put("doctorName", doctorVO.getName());
        paramMap.put("patientId", patientVO.getId());
        paramMap.put("content", content);
        paramMap.put("targetPage", String.format(reservationProperties.getConsultReservationInfoPage(), consultId));
        log.info("准备发送电话，视频咨询确认微信模板消息，参数内容：paramMap={}", JSON.toJSONString(paramMap));
        patientFeignPlus.sendMessageNew(new TemplateMessageVO(reservationProperties.getPlatformId(), reservationProperties.getScalePhoneConsultTemplateId(), JSON.toJSONString(paramMap)));
    }

    /**
     * 根据咨询类型获取公众号消息内容
     * @param message 消息对象
     * @return 格式化后的消息内容
     */
    protected String getContent(ConsultReservationInfoMessage message) {
        boolean isVideoConsult = ObjectUtil.equals(message.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue());
        String formatTime = DateUtil.format(DateUtil.parse(message.getConfirmTime(), "yyyy-MM-dd HH:mm:ss"), "MM月dd日 HH:mm");

        if (isVideoConsult) {
            // 视频咨询
            log.info("开始发送视频咨询提醒公众号消息,eventType:{}, consultId:{}", message.getEventType(), message.getConsultId());
            return String.format(reservationProperties.getConfirmVideoConsultMsg(), formatTime);
        } else {
            // 电话咨询
            log.info("开始发送电话咨询提醒公众号消息,eventType:{}, consultId:{}", message.getEventType(), message.getConsultId());
            return String.format(reservationProperties.getConfirmPhoneConsultMsg(), formatTime);
        }
    }

    /**
     * 根据事件类型和咨询类型获取提醒消息内容
     * @param message 消息对象
     * @param isVideoConsult 是否为视频咨询
     * @return 消息内容
     */
    protected String getRemindContent(ConsultReservationInfoMessage message, boolean isVideoConsult) {
        Integer eventType = message.getEventType();

        // 未确认超时提醒
        if (ObjectUtil.equals(eventType, ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS.getValue())
                || ObjectUtil.equals(eventType, ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS_VIDEO.getValue())) {
            return isVideoConsult
                    ? reservationProperties.getVideoConsultTimeOutNoConfirmMsgContent()
                    : reservationProperties.getPhoneConsultTimeOutNoConfirmMsgContent();
        }

        // 确认后未通话超时提醒
        if (ObjectUtil.equals(eventType, ConsultReservationEventTypeEnum.NO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT.getValue())
                || ObjectUtil.equals(eventType, ConsultReservationEventTypeEnum.NO_VIDEO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT.getValue())) {
            return isVideoConsult
                    ? reservationProperties.getVideoConsultConfirmTimeNoStartMsgContent()
                    : reservationProperties.getPhoneConsultConfirmTimeNoStartMsgContent();
        }

        return "";
    }
}
