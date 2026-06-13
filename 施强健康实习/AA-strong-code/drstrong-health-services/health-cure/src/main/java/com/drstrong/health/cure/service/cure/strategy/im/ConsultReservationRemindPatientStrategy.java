package com.drstrong.health.cure.service.cure.strategy.im;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.ConsultReservationEventTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.ConsultReservationInfoMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.constants.ConsultReservationImMsgConstant;
import com.drstrong.health.cure.dto.ConsultReservationMessageRequest;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.util.ImMsgSettingUtil;
import com.drstrong.health.imapi.domain.dto.CustomMessageAndExtDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;


/**
 * 医生未确认IM提醒
 */
@Component
@Slf4j
public class ConsultReservationRemindPatientStrategy extends AbstractConsultReservationImStrategy {

    @Override
    protected List<ConsultReservationEventTypeEnum> getSupportedEvents() {
        return Arrays.asList(
                ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS,
                ConsultReservationEventTypeEnum.NO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT,
                ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS_VIDEO,
                ConsultReservationEventTypeEnum.NO_VIDEO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT
        );
    }

    @Override
    protected ConsultReservationEventTypeEnum getEventType(ConsultReservationMessageRequest request) {
        // 如果 request 中已经指定了事件类型，直接返回
        if (ObjectUtil.isNotNull(request.getEventTypeEnum())) {
            return request.getEventTypeEnum();
        }

        // 否则返回默认事件类型（提醒类型不区分电话和视频）
        return ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS;
    }


    @Override
    protected ConsultReservationInfoMessage buildMessage(ConsultReservationMessageRequest request) {
        ConsultReservationInfoMessage message = new ConsultReservationInfoMessage();
        // 根据咨询类型判断是电话咨询还是视频咨询
        boolean isVideoConsult = ObjectUtil.equals(request.getConsult().getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue());

        if (isVideoConsult) {
            // 视频咨询
            message.setTitle(ConsultReservationImMsgConstant.VIDEO_CONSULTATION);
            ConsultReservationEventTypeEnum eventTypeEnum = request.getEventTypeEnum();
            if (ObjectUtil.equals(eventTypeEnum, ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS_VIDEO)) {
                message.setSubTitle(ConsultReservationImMsgConstant.DOCTOR_NOT_CONFIRMED_VIDEO_TITLE);
            } else if (ObjectUtil.equals(eventTypeEnum, ConsultReservationEventTypeEnum.NO_VIDEO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT)) {
                message.setSubTitle(ConsultReservationImMsgConstant.DOCTOR_NOT_CALL_VIDEO_TITLE);
            }
        } else {
            // 电话咨询
            message.setTitle(ConsultReservationImMsgConstant.TELEPHONE_CONSULTATION);
            ConsultReservationEventTypeEnum eventTypeEnum = request.getEventTypeEnum();
            if (ObjectUtil.equals(eventTypeEnum, ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS)) {
                message.setSubTitle(ConsultReservationImMsgConstant.DOCTOR_NOT_CONFIRMED_TITLE);
            } else if (ObjectUtil.equals(eventTypeEnum, ConsultReservationEventTypeEnum.NO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT)) {
                message.setSubTitle(ConsultReservationImMsgConstant.DOCTOR_NOT_CALL_TITLE);
            }
        }

        return message;
    }

    @Override
    protected void sendToIm(ConsultReservationInfoMessage message) {
        try {
            // 获取群组 ID（医生 + 患者）
            CommonResponse<String> response = imServicePlus.getGroupId(message.getUcDoctorId(), message.getUcPatientId());
            Map<String, Object> bodyMap = BeanUtil.beanToMap(message);
            bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CONSULT_NOT_CONFIRMED));
            CustomMessageAndExtDTO messageAndExtDTO = CustomMessageAndExtDTO.builder()
                    .groupId(response.getData())
                    .msgType(StrUtil.toString(MsgTypeEnum.CONSULT_RESERVATION_TIME_OUT_NOT_CONFIRMED.getBusinessType()))
                    .bodyMap(bodyMap)
                    .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CONSULT_NOT_CONFIRMED))
                    .build();
            imServicePlus.sendCustomMessageAndExtToGroupByAdmin(messageAndExtDTO);
            // 判断是否为视频咨询
            boolean isVideoConsult = ObjectUtil.equals(message.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue());

            // 根据事件类型和咨询类型获取公众号消息内容
            String content = getRemindContent(message, isVideoConsult);

            if (StrUtil.isEmpty(content)) {
                log.warn("未找到对应的提醒消息内容，eventType:{}, consultType:{}", message.getEventType(), message.getConsultType());
                return;
            }

            String consultTypeDesc = isVideoConsult ? "视频" : "电话";
            log.info("开始发送{}咨询提醒公众号消息,eventType:{}, consultId:{}", consultTypeDesc, message.getEventType(), message.getConsultId());

            log.info("开始发送电话咨询提醒公众号消息,eventType:{}, consultId:{}", message.getEventType(), message.getConsultId());
            pushConfirmPhoneConsultWxMsg(message.getUcDoctorId(), message.getUcPatientId(), message.getConsultId(), content);
        } catch (Exception e) {
            log.error("【IM咨询预约提醒消息发送失败】eventType={}, consultId={}, error={}", message.getEventType(), message.getConsultId(), e.getMessage(), e);
            throw new BusinessException("IM消息发送失败：" + e.getMessage());
        }
    }
}
