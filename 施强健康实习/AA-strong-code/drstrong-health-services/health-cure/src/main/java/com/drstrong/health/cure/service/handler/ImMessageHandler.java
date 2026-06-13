package com.drstrong.health.cure.service.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.support.ImMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.util.ImMsgSettingUtil;
import com.drstrong.health.cure.util.JacksonUtils;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.GroupMemberVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class ImMessageHandler {

    @Autowired
    ImServiceApi imServiceApi;
    @Resource
    ImGroupCommonApi imGroupCommonApi;

    @Resource
    private ImMsgSettingUtil imMsgSettingUtil;

    /**
     * 根据群组id发送消息到im服务
     *
     * @param groupId
     * @param msgType
     * @param imMessage
     */
    public void sendCustomMessageByDoctorAssistant(String groupId, Integer msgType, ImMessage imMessage) {
        log.info("start sendMessageWithGroupId,to:[{}] msgType:[{}] content:[{}]", groupId, msgType, imMessage);
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageToGroupByDoctorAssistant(groupId, msgType.toString(), JacksonUtils.beanToMap(imMessage));
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendMessageWithGroupId success, to:[{}] msgType:[{}] content:[{}],return messageId：【{}】", groupId, msgType, imMessage, msgId);
        } else {
            log.error("sendMessageWithGroupId failed, to:[{}] msgType:[{}] content:[{}], caused by:{}", groupId, msgType, imMessage, response.getMsg());
            throw new BusinessException("发送im消息失败");
        }
    }

    public void sendCustomMessageAndExtByDoctorAssistant(String groupId, Integer msgType, ImMessage imMessage, ImMsgSettingUtil.ConfigType configType) {
        log.info("start sendCustomMessageAndExtByDoctorAssistant,to:[{}] msgType:[{}] content:[{}]", groupId, msgType, imMessage);
        Map<String, Object> bodyMap = JacksonUtils.beanToMap(imMessage);
        bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(configType));
        CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                .groupId(groupId)
                .msgType(String.valueOf(msgType))
                .bodyMap(bodyMap)
                .extMap(imMsgSettingUtil.buildImSettingExtMap(configType))
                .build();
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageAndExtToGroupByDoctorAssistant(customMessageAndExtDTO);
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendCustomMessageAndExtByDoctorAssistant success, to:[{}] msgType:[{}] content:[{}],return messageId：【{}】", groupId, msgType, imMessage, msgId);
        } else {
            log.error("sendCustomMessageAndExtByDoctorAssistant failed, to:[{}] msgType:[{}] content:[{}], caused by:{}", groupId, msgType, imMessage, response);
            throw new BusinessException("发送im消息失败");
        }
    }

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
            throw new BusinessException("发送im消息失败");
        }
    }

    public void sendMessageAndExtWithGroupId(UserTypeEnum fromType, String from, String groupId, Integer msgType, ImMessage imMessage, ImMsgSettingUtil.ConfigType configType) {
        String description = fromType.getDescription();
        log.info("start sendMessageAndExtWithGroupId, fromType:[{}] from:[{}] to:[{}] msgType:[{}] content:[{}]", description, from, groupId, msgType, imMessage);
        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setFromType(fromType);
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(msgType);
        messageDTO.setFrom(from);
        messageDTO.setTo(groupId);
        Map<String, Object> bodyMap = JacksonUtils.beanToMap(imMessage);
        bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(configType));
        messageDTO.setData(bodyMap);
        messageDTO.setExtension(imMsgSettingUtil.buildImSettingExtMap(configType));
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageAndExtWithGroup(messageDTO);
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendMessageAndExtWithGroupId success, fromType:[{}] from:[{}] to:[{}] msgType:[{}] content:[{}],return messageId：【{}】", description, from, groupId, msgType, messageDTO, msgId);
        } else {
            log.error("sendMessageAndExtWithGroupId failed, fromType:[{}] from:[{}] to:[{}] msgType:[{}] content:[{}], caused by:{}", description, from, groupId, msgType, messageDTO, response);
            throw new BusinessException("发送im消息失败");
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
            throw new BusinessException("发送im消息失败");
        }
    }

    public void sendMessageAndExtWithDoctorIdAndPatientId(UserTypeEnum fromType, String from, Long doctorId, Long patientId, Integer msgType, ImMessage imMessage, ImMsgSettingUtil.ConfigType configType) {
        log.info("start sendMessageAndExtWithDoctorIdAndPatientId, from:[{}] doctorId:[{}] patientId:[{}] msgType:[{}] content:[{}]", from, doctorId, patientId, msgType, imMessage);
        CustomMessagePatientDoctorDTO messageDTO = new CustomMessagePatientDoctorDTO();
        messageDTO.setFromType(fromType);
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(msgType);
        messageDTO.setFrom(from);
        messageDTO.setDoctorId(doctorId);
        messageDTO.setPatientId(patientId);
        Map<String, Object> bodyMap = JacksonUtils.beanToMap(imMessage);
        bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(configType));
        messageDTO.setData(bodyMap);
        messageDTO.setExtension(imMsgSettingUtil.buildImSettingExtMap(configType));
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageAndExtWithPatientDoctor(messageDTO);
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendMessageAndExtWithDoctorIdAndPatientId success, from:[{}] doctorId:[{}] patientId:[{}] msgType:[{}] content:[{}],return messageId：【{}】", from, doctorId, patientId, msgType, imMessage, msgId);
        } else {
            log.error("sendMessageAndExtWithDoctorIdAndPatientId failed, from:[{}] doctorId:[{}] patientId:[{}] msgType:[{}] content:[{}], caused by:{}", from, doctorId, patientId, msgType, imMessage, response);
            throw new BusinessException("发送im消息失败");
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

    /**
     * 发送自定义消息（有body和ext）
     */
    public void sendCustomMessageAndExtToGroupByAdmin(CustomMessageAndExtDTO customMessageAndExtDTO) {
        log.info("start sendCustomMessageAndExtToGroupByAdmin, customMessageAndExtDTO:{}", JSON.toJSONString(customMessageAndExtDTO));
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendCustomMessageAndExtToGroupByAdmin success, customMessageAndExtDTO:{}, return messageId：【{}】",customMessageAndExtDTO, msgId);
        } else {
            log.error("sendCustomMessageAndExtToGroupByAdmin failed, customMessageAndExtDTO:{}, caused by:{}", customMessageAndExtDTO, response);
        }
    }

    /**
     * 发送定向消息
     * @param directedMessageDTO
     */
    public void sendDirectedMessage(DirectedMessageDTO directedMessageDTO) {
        log.info("start sendDirectedMessage,sendDirectedMessage:[{}]", JSON.toJSONString(directedMessageDTO));
        CommonResponse<MsgVO> response = imServiceApi.sendDirectedMessage(directedMessageDTO);
        if (response != null && response.isSuccess()) {
            String msgId = response.getData().getMsgId();
            log.info("sendDirectedMessage success, directedMessageDTO:[{}],return messageId：【{}】", JSON.toJSONString(directedMessageDTO), msgId);
        } else {
            log.error("sendDirectedMessage failed, directedMessageDTO:[{}], caused by:{}", JSON.toJSONString(directedMessageDTO), response.getMsg());
            throw new BusinessException("发送im消息失败");
        }
    }

    /**
     * 获取群成员
     * @param groupId
     */
    public GroupMemberVO getGroupMembers(String groupId) {
        log.info("start getGroupMembers,groupId:[{}]", groupId);
        CommonResponse<GroupMemberVO> response = imGroupCommonApi.getGroupMembers(groupId);
        if (response != null && response.isSuccess()) {
            log.info("sendDirectedMessage success, getGroupMembers:[{}],return response：【{}】", groupId, JSON.toJSONString(response));
            return response.getData();
        } else {
            log.error("sendDirectedMessage failed, getGroupMembers:[{}], caused by:{}", groupId, response.getMsg());
            throw new BusinessException("发送im消息失败");
        }
    }
}
