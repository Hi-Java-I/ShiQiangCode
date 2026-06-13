package com.drstrong.health.cure.service.cure.strategy.im;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.ConsultReservationEventTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.ConsultReservationInfoMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.constants.ConsultReservationImMsgConstant;
import com.drstrong.health.cure.dto.ConsultReservationMessageRequest;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.util.ImMsgSettingUtil;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;


@Component
@Slf4j
public class PatientApplyPhoneConsultImStrategy extends AbstractConsultReservationImStrategy {
    @Override
    protected ConsultReservationInfoMessage buildMessage(ConsultReservationMessageRequest request) {
        ConsultReservationInfoMessage msg = new ConsultReservationInfoMessage();
        // 根据咨询类型判断是电话咨询还是视频咨询
        boolean isVideoConsult = ObjectUtil.equals(request.getConsult().getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue());

        if (isVideoConsult) {
            // 视频咨询
            msg.setTitle(ConsultReservationImMsgConstant.VIDEO_CONSULTATION);
            msg.setTitleToPatient(ConsultReservationImMsgConstant.VIDEO_CONSULTATION_APPLICATION);
            msg.setTitleToDoctor(ConsultReservationImMsgConstant.VIDEO_CONSULTATION_APPLICATION);
            msg.setTitleToBd(ConsultReservationImMsgConstant.VIDEO_CONSULTATION_APPLICATION);
            msg.setTitleToDoctorAssistant(ConsultReservationImMsgConstant.VIDEO_CONSULTATION_APPLICATION);
        } else {
            // 电话咨询
            msg.setTitle(ConsultReservationImMsgConstant.TELEPHONE_CONSULTATION);
            msg.setTitleToPatient(ConsultReservationImMsgConstant.TELEPHONE_CONSULTATION_APPLICATION);
            msg.setTitleToDoctor(ConsultReservationImMsgConstant.TELEPHONE_CONSULTATION_APPLICATION);
            msg.setTitleToBd(ConsultReservationImMsgConstant.TELEPHONE_CONSULTATION_APPLICATION);
            msg.setTitleToDoctorAssistant(ConsultReservationImMsgConstant.TELEPHONE_CONSULTATION_APPLICATION);
        }
        return msg;
    }

    @Override
    protected ConsultReservationEventTypeEnum getEventType(ConsultReservationMessageRequest request) {
        // 如果 request 中已经指定了事件类型，直接返回
        if (ObjectUtil.isNotNull(request.getEventTypeEnum())) {
            return request.getEventTypeEnum();
        }

        // 否则根据咨询类型返回默认事件类型
        boolean isVideoConsult = ObjectUtil.equals(request.getConsult().getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue());
        return isVideoConsult
                ? ConsultReservationEventTypeEnum.PATIENT_VIDEO_CONSULTATION_APPLICATION
                : ConsultReservationEventTypeEnum.PATIENT_TELEPHONE_CONSULTATION_APPLICATION;
    }

    @Override
    protected List<ConsultReservationEventTypeEnum> getSupportedEvents() {
        return Arrays.asList(
                ConsultReservationEventTypeEnum.PATIENT_TELEPHONE_CONSULTATION_APPLICATION,
                ConsultReservationEventTypeEnum.PATIENT_VIDEO_CONSULTATION_APPLICATION
        );
    }

    @Override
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

            // 根据咨询类型选择配置类型
            boolean isVideoConsult = ObjectUtil.equals(message.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue());
            ImMsgSettingUtil.ConfigType configType = isVideoConsult
                    ? ImMsgSettingUtil.ConfigType.VIDEO_CONSULT_APPLY
                    : ImMsgSettingUtil.ConfigType.PHONE_CONSULT_APPLY;


            // 消息内容
            Map<String, Object> bodyMap = BeanUtil.beanToMap(message);
            bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(configType));
            customMessageDTO.setData(bodyMap);
            customMessageDTO.setExtension(imMsgSettingUtil.buildImSettingExtMap(configType));
            imServicePlus.sendCustomMessageAndExtWithGroup(customMessageDTO);
        } catch (Exception e) {
            log.error("【IM咨询预约消息发送失败】eventType={}, consultId={}, error={}", message.getEventType(), message.getConsultId(), e.getMessage(), e);
            throw new BusinessException("IM消息发送失败：" + e.getMessage());
        }
    }

}
