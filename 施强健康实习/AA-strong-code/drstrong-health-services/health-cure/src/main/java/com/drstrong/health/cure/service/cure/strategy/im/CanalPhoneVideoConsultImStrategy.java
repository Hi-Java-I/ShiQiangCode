package com.drstrong.health.cure.service.cure.strategy.im;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ConsultReservationEventTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.ConsultReservationInfoMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.cure.constants.ConsultReservationImMsgConstant;
import com.drstrong.health.cure.dto.ConsultReservationMessageRequest;
import com.drstrong.health.cure.entity.ConsultReservationInfo;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.plus.TcccServiceFeignPlus;
import com.drstrong.health.message.model.request.TcccInspectionRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * @author dmg
 * @date 2025/12/16 星期二
 */

@Component
@Slf4j
public class CanalPhoneVideoConsultImStrategy extends AbstractConsultReservationImStrategy {

    @Resource
    private TcccServiceFeignPlus tcccServiceFeignPlus;

    @Override
    protected List<ConsultReservationEventTypeEnum> getSupportedEvents() {
        return Arrays.asList(
                ConsultReservationEventTypeEnum.PHONE_CONSULTATION_ENDED,
                ConsultReservationEventTypeEnum.VIDEO_CONSULTATION_ENDED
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
                ? ConsultReservationEventTypeEnum.VIDEO_CONSULTATION_ENDED
                : ConsultReservationEventTypeEnum.PHONE_CONSULTATION_ENDED;
    }

    @Override
    protected ConsultReservationInfoMessage buildMessage(ConsultReservationMessageRequest request) {
        ConsultReservationInfoMessage msg = new ConsultReservationInfoMessage();
        ConsultReservationInfo reservationInfo = request.getReservationInfo();
        // 根据咨询类型判断是电话咨询还是视频咨询
        boolean isVideoConsult = ObjectUtil.equals(request.getConsult().getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue());
        if (isVideoConsult) {
            // 视频咨询
            msg.setTitleToPatient(ConsultReservationImMsgConstant.VIDEO_CONSULTATION_END);
            msg.setTitleToDoctor(ConsultReservationImMsgConstant.VIDEO_CONSULTATION_END);
            msg.setTitleToBd(ConsultReservationImMsgConstant.VIDEO_CONSULTATION_END);
            msg.setTitleToDoctorAssistant(ConsultReservationImMsgConstant.VIDEO_CONSULTATION_END);
            msg.setRealStartTime(ObjectUtil.equals(reservationInfo.getCommunicationStatus(), ConsultReservationInfo.NOT_IN_PROGRESS) ? null : parseLocalDateTime(reservationInfo.getRealStartTime()));
        } else {
            // 电话咨询
            msg.setTitleToPatient(ConsultReservationImMsgConstant.PHONE_CONSULTATION_END);
            msg.setTitleToDoctor(ConsultReservationImMsgConstant.PHONE_CONSULTATION_END);
            msg.setTitleToBd(ConsultReservationImMsgConstant.PHONE_CONSULTATION_END);
            msg.setTitleToDoctorAssistant(ConsultReservationImMsgConstant.PHONE_CONSULTATION_END);
            //查询通话记录(首次通话开始时间)
            TcccInspectionRequest inspectionRequest = TcccInspectionRequest.builder()
                    .businessId(reservationInfo.getConsultId())
                    .businessType(2)
                    .calleeType(AccountTypeEnum.PATIENT.getValue())
                    .calleeUcUserId(StrUtil.toString(reservationInfo.getUcPatientId()))
                    .callerType(AccountTypeEnum.DOCTOR.getValue())
                    .callerUcUserId(StrUtil.toString(reservationInfo.getUcDoctorId()))
                    .build();
            List<CallDetailRecordVO> consultCallRecords = tcccServiceFeignPlus.findConsultCallRecords(inspectionRequest);
            consultCallRecords.stream()
                    .filter(r -> r.getTcccStartTime() != null)
                    .min(Comparator.comparing(CallDetailRecordVO::getId))
                    .map(CallDetailRecordVO::getTcccStartTime)
                    .map(d -> DateUtil.parseDateToString(d, DateUtil.DATE_TIME_FORMAT))
                    .ifPresent(msg::setRealStartTime);
        }
        return msg;
    }

    @Override
    protected void sendToIm(ConsultReservationInfoMessage message) {
        try {
            // 获取群组 ID（医生 + 患者）
            CommonResponse<String> response = imServicePlus.getGroupId(message.getUcDoctorId(), message.getUcPatientId());
            if (response == null || !response.isSuccess() || StrUtil.isEmpty(response.getData())) {
                log.error("获取群组ID失败，无法发送IM消息, consultId:{}, ucDoctorId:{}, ucPatientId:{}",
                        message.getConsultId(), message.getUcDoctorId(), message.getUcPatientId());
                return;
            }
            String groupId = response.getData();
            Integer msgType = MsgTypeEnum.END_CONSULT_CARD.getBusinessType();
            // 将 message 对象转换为 Map
            Map<String, Object> contentMap = BeanUtil.beanToMap(message);

            imServicePlus.sendCustomMessageToGroupByAdmin(groupId, msgType, contentMap);

            log.info("【IM咨询预约结束消息发送成功】eventType={}, consultId={}, groupId={}",
                    message.getEventType(), message.getConsultId(), groupId);
        } catch (Exception e) {
            log.error("【IM咨询预约结束消息发送失败】eventType={}, consultId={}, error={}",
                    message.getEventType(), message.getConsultId(), e.getMessage(), e);
            throw new BusinessException("IM消息发送失败：" + e.getMessage());
        }
    }
}
