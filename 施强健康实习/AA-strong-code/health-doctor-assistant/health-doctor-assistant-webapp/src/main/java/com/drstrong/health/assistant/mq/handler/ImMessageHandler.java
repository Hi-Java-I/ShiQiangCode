package com.drstrong.health.assistant.mq.handler;

import com.drstrong.health.assistant.util.JacksonUtils;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.im.support.ImMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ImMessageHandler {

    @Autowired
    ImServiceApi imServiceApi;

    /**
     * 根据群组id发送消息到im服务
     *
     * @param from
     * @param groupId
     * @param msgType
     * @param imMessage
     */
    public void sendMessageWithGroupId(UserTypeEnum fromType, String from, String groupId, Integer msgType, ImMessage imMessage) {
        String description = fromType.getDescription();
        log.info("start sendMessageWithGroupId, fromType:[{}] from:[{}] to:[{}] msgType:[{}] content:[{}]", description, from, groupId, msgType, imMessage);
        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setFromType(fromType);
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(msgType);
        messageDTO.setFrom(from);
        messageDTO.setTo(groupId);
        messageDTO.setData(JacksonUtils.beanToMap(imMessage));
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithGroup(messageDTO);
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendMessageWithGroupId success, fromType:[{}] from:[{}] to:[{}] msgType:[{}] content:[{}],return messageId：【{}】", description, from, groupId, msgType, imMessage, msgId);
        } else {
            log.error("sendMessageWithGroupId failed, fromType:[{}] from:[{}] to:[{}] msgType:[{}] content:[{}], caused by:{}", description, from, groupId, msgType, imMessage, response.getMsg());
        }
    }


    /**
     * 根据doctorId和patientId发送消息到im服务
     *
     * @param from
     * @param doctorId
     * @param patientId
     * @param msgType
     * @param imMessage
     */
    public void sendMessageWithDoctorIdAndPatientId(UserTypeEnum fromType, String from, Long doctorId, Long patientId, Integer msgType, ImMessage imMessage) {
        log.info("start sendMessageWithDoctorIdAndPatientId, from:[{}] doctorId:[{}] patientId:[{}] msgType:[{}] content:[{}]", from, doctorId, patientId, msgType, imMessage);
        CustomMessagePatientDoctorDTO messageDTO = new CustomMessagePatientDoctorDTO();
        messageDTO.setFromType(fromType);
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(msgType);
        messageDTO.setFrom(from);
        messageDTO.setDoctorId(doctorId);
        messageDTO.setPatientId(patientId);
        messageDTO.setData(JacksonUtils.beanToMap(imMessage));
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithPatientDoctor(messageDTO);
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendMessageWithDoctorIdAndPatientId success, from:[{}] doctorId:[{}] patientId:[{}] msgType:[{}] content:[{}],return messageId：【{}】", from, doctorId, patientId, msgType, imMessage, msgId);
        } else {
            log.error("sendMessageWithDoctorIdAndPatientId failed, from:[{}] doctorId:[{}] patientId:[{}] msgType:[{}] content:[{}], caused by:{}", from, doctorId, patientId, msgType, imMessage, response.getMsg());
        }
    }

    /**
     * 以管理员身份给群组发送自定义消息
     *
     * @param groupId
     * @param msgType
     * @param imMessage
     * @return
     * @author lx
     * @date 2022/1/18 10:21
     */
    public void sendCustomMessageToGroupByAdmin(String groupId, Integer msgType, ImMessage imMessage) {
        log.info("start sendCustomMessageToGroupByAdmin, to:[{}] msgType:[{}] content:[{}]", groupId, msgType, imMessage);
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(msgType),JacksonUtils.beanToMap(imMessage));
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendCustomMessageToGroupByAdmin success, to:[{}] msgType:[{}] content:[{}],return messageId：【{}】",groupId, msgType, imMessage, msgId);
        } else {
            log.error("sendCustomMessageToGroupByAdmin failed, to:[{}] msgType:[{}] content:[{}], caused by:{}", groupId, msgType, imMessage, response.getMsg());
        }
    }
}
