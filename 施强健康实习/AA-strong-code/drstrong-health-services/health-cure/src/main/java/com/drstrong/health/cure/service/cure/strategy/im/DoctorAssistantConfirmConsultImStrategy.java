package com.drstrong.health.cure.service.cure.strategy.im;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.ConsultReservationEventTypeEnum;
import com.drstrong.health.common.im.ConsultReservationInfoMessage;
import com.drstrong.health.cure.constants.ConsultReservationImMsgConstant;
import com.drstrong.health.cure.dto.ConsultReservationMessageRequest;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
public class DoctorAssistantConfirmConsultImStrategy extends AbstractConsultReservationImStrategy {


    @Override
    protected List<ConsultReservationEventTypeEnum> getSupportedEvents() {
        return Arrays.asList(
                ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_PHONE_CONSULTATION,
                ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_DOCTOR_ADJUSTS_CALL_TIME,
                ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_VIDEO_CONSULTATION,
                 ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_DOCTOR_ADJUSTS_VIDEO_CALL_TIME
        );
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
                ? ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_VIDEO_CONSULTATION
                : ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_PHONE_CONSULTATION;
    }


    @Override
    protected ConsultReservationInfoMessage buildMessage(ConsultReservationMessageRequest request) {
        ConsultReservationInfoMessage msg = new ConsultReservationInfoMessage();
        // 根据咨询类型判断是电话咨询还是视频咨询
        boolean isVideoConsult = ObjectUtil.equals(request.getConsult().getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue());

        if (isVideoConsult) {
            // 视频咨询
            if (BooleanUtil.isTrue(request.isFirstConfirm())) {
                msg.setTitleToPatient(ConsultReservationImMsgConstant.DOCTOR_CONFIRM_VIDEO_CONSULTATION);
                msg.setTitleToDoctor(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_CONFIRM_VIDEO_CONSULTATION);
                msg.setTitleToBd(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_CONFIRM_VIDEO_CONSULTATION);
                msg.setTitleToDoctorAssistant(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_CONFIRM_VIDEO_CONSULTATION);
            } else {
                msg.setTitleToPatient(ConsultReservationImMsgConstant.DOCTOR_ADJUST_VIDEO_CONSULTATION);
                msg.setTitleToDoctor(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_ADJUST_VIDEO_CONSULTATION);
                msg.setTitleToBd(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_ADJUST_VIDEO_CONSULTATION);
                msg.setTitleToDoctorAssistant(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_ADJUST_VIDEO_CONSULTATION);
            }
        } else {
            // 电话咨询
            if (BooleanUtil.isTrue(request.isFirstConfirm())) {
                msg.setTitleToPatient(ConsultReservationImMsgConstant.DOCTOR_CONFIRM_TELEPHONE_CONSULTATION);
                msg.setTitleToDoctor(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_CONFIRM_TELEPHONE_CONSULTATION);
                msg.setTitleToBd(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_CONFIRM_TELEPHONE_CONSULTATION);
                msg.setTitleToDoctorAssistant(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_CONFIRM_TELEPHONE_CONSULTATION);
            } else {
                msg.setTitleToPatient(ConsultReservationImMsgConstant.DOCTOR_ADJUST_TELEPHONE_CONSULTATION);
                msg.setTitleToDoctor(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_ADJUST_TELEPHONE_CONSULTATION);
                msg.setTitleToBd(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_ADJUST_TELEPHONE_CONSULTATION);
                msg.setTitleToDoctorAssistant(ConsultReservationImMsgConstant.ASSISTANT_DOCTOR_ADJUST_TELEPHONE_CONSULTATION);
            }
        }
        return msg;
    }

    @Override
    protected void sendToIm(ConsultReservationInfoMessage message) {
        super.sendToIm(message);
        String content = getContent(message);
        //发送公众号消息
        pushConfirmPhoneConsultWxMsg(message.getUcDoctorId(), message.getUcPatientId(), message.getConsultId(), content);
    }
}
