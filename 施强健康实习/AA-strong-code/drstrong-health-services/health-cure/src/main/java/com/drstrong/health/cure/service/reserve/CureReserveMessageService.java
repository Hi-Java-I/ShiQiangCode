package com.drstrong.health.cure.service.reserve;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.OfflineRegistrationMessage;
import com.drstrong.health.common.im.RevisitAppointmentConfirmMessage;
import com.drstrong.health.common.im.System50Msg;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.config.ImMsgConfig;
import com.drstrong.health.cure.constants.ReserveQueryPopConstant;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.plus.ImServicePlus;
import com.drstrong.health.cure.service.ICureReserveOrderService;
import com.drstrong.health.cure.service.handler.ImMessageHandler;
import com.drstrong.health.cure.util.DateStrUtil;
import com.drstrong.health.cure.util.ImMsgSettingUtil;
import com.drstrong.health.cure.util.JacksonUtils;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberVO;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/8/18 16:25
 */
public abstract class CureReserveMessageService {
    @Resource
    private ICureReserveOrderService cureReserveOrderService;
    @Resource
    private ImServicePlus imServicePlus;
    @Autowired
    ImMessageHandler imMessageHandler;

    @Resource
    private ImMsgSettingUtil imMsgSettingUtil;

    @Resource
    private ImMsgConfig imMsgConfig;

    public void pushAllMessage(CureReserveOrder cureReserveOrder) {
        // 1. send IM message
        pushReserveIMCard(cureReserveOrder);

        // 2. send wechat template message
        pushReserveWeChatMessage(cureReserveOrder);
    }


    public abstract void pushReserveIMCard(CureReserveOrder cureReserveOrder);


    public abstract void pushReserveWeChatMessage(CureReserveOrder cureReserveOrder);

    public Map<String, Object> buildDefaultRequireReplyTemplateMsgBO(CureReserveOrder cureReserveOrder) {
        Map<String, Object> paramMap = Maps.newHashMap();
        paramMap.put("patientId", cureReserveOrder.getPatientId());
        paramMap.put("reserveId", cureReserveOrder.getId());
        paramMap.put("doctorName", cureReserveOrder.getDoctorName());
        paramMap.put("reserveDate", DateStrUtil.dateConversion(cureReserveOrder.getReserveDate()));
        paramMap.put("currentDate", DateStrUtil.dateConversion(DateUtil.date()));
        return paramMap;
    }

    public CustomMessagePatientDoctorDTO buildCustomMessagePatientDoctorDTO(CureReserveOrder cureReserveOrder, Integer msgType) {
        Integer role = UserUtil.getRole();
        //获取预约ID
        Wrapper<CureReserveOrder> wrapper = Wrappers.<CureReserveOrder>lambdaQuery().eq(CureReserveOrder::getReserveSn, cureReserveOrder.getReserveSn());
        CureReserveOrder one = cureReserveOrderService.getOne(wrapper);
        //发送im卡片消息
        CustomMessagePatientDoctorDTO messageDTO = new CustomMessagePatientDoctorDTO();
        messageDTO.setFromType(AccountTypeEnum.getUserTypeByAccountType(role));
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setFrom(String.valueOf(UserUtil.getUserId()));
        messageDTO.setDoctorId(cureReserveOrder.getUcDoctorId());
        messageDTO.setPatientId(cureReserveOrder.getUcPatientId());
        messageDTO.setMsgType(msgType);
        OfflineRegistrationMessage imMessage = new OfflineRegistrationMessage();
        imMessage.setHospitalName(cureReserveOrder.getHospitalName());
        imMessage.setDoctorName(cureReserveOrder.getDoctorName());
        imMessage.setReserveDate(DateStrUtil.dateConversion(cureReserveOrder.getReserveDate()));
        imMessage.setReserveId(one.getId());
        imMessage.setCustomDesc(MsgTypeEnum.getDescriptionByValue(messageDTO.getMsgType()));
        messageDTO.setData(JacksonUtils.beanToMap(imMessage));
        return messageDTO;
    }

    public RevisitAppointmentConfirmMessage buildCustomMessageByRevisitAppointmentConfirmMessage(CureReserveOrder cureReserveOrder, Integer msgType) {
        //获取预约ID
        //发送im卡片消息
        RevisitAppointmentConfirmMessage imMessage = BeanUtil.toBean(cureReserveOrder, RevisitAppointmentConfirmMessage.class);
        imMessage.setReserveId(cureReserveOrder.getId());
        imMessage.setDepartmentName(cureReserveOrder.getDepartment());
        imMessage.setReserveDateStr(DateUtil.format(cureReserveOrder.getReserveDate(), "yyyy-MM-dd"));
        imMessage.setReserveDateDetail(cureReserveOrder.getReserveDateDetail());
        imMessage.setRevisitType(cureReserveOrder.getRevisitType());
        imMessage.setCustomDesc(MsgTypeEnum.getDescriptionByValue(msgType));
        return imMessage;
    }

    public String getGroupId(String configSend, Integer role, Long ucDoctorId, Long ucPatientId) {
        JSONObject sendImCardJson = JSONObject.parseObject(configSend);
        ImGroupTypeEnum imGroupTypeEnum = ImGroupTypeEnum.getByValue(sendImCardJson.getIntValue(String.valueOf(role)));
        PatientGroupChatIdDTO response = imServicePlus.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, imGroupTypeEnum.getValue());
        switch (imGroupTypeEnum) {
            case DOCTOR_PATIENT_GROUP:
                return response.getGroupId();
            case PATIENT_PRIVATE_GROUP:
                return response.getPrivateGroupId();
            case PATIENT_MEDICAL_GUIDE_GROUP:
                return response.getGuideConsultGroupId();
            case DOCTOR_PRIVATE_GROUP:
                return response.getDoctorGroupId();
            default:
                break;
        }
        return null;
    }
    public DirectedMessageDTO getDirectedMessageDTO(String from, Long ucUserId, MsgTypeEnum msgTypeEnum,Integer msgTypeInteger,UserTypeEnum userType,
                                                    RevisitAppointmentConfirmMessage messageDTO, String groupId, List<String> groupMember) {
        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        if (Objects.nonNull(msgTypeInteger)) {
            directedMessageDTO.setMsgType(msgTypeInteger);
        } else {
            directedMessageDTO.setMsgType(msgTypeEnum.getBusinessType());
        }
        directedMessageDTO.setFromType(userType);
        directedMessageDTO.setUcUserId(ucUserId);
        directedMessageDTO.setTo(groupId);
        directedMessageDTO.setFrom(from);
        directedMessageDTO.setUsers(groupMember);
        directedMessageDTO.setData(JacksonUtils.beanToMap(messageDTO));
        return directedMessageDTO;
    }

    public DirectedMessageDTO getDirectedMessageAndExtDTO(String from, Long ucUserId, MsgTypeEnum msgTypeEnum,Integer msgTypeInteger,UserTypeEnum userType,
                                                    RevisitAppointmentConfirmMessage messageDTO, String groupId, List<String> groupMember) {
        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        if (Objects.nonNull(msgTypeInteger)) {
            directedMessageDTO.setMsgType(msgTypeInteger);
        } else {
            directedMessageDTO.setMsgType(msgTypeEnum.getBusinessType());
        }
        directedMessageDTO.setFromType(userType);
        directedMessageDTO.setUcUserId(ucUserId);
        directedMessageDTO.setTo(groupId);
        directedMessageDTO.setFrom(from);
        directedMessageDTO.setUsers(groupMember);
        Map<String, Object> bodyMap = JacksonUtils.beanToMap(messageDTO);
        bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.FOLLOW_UP_APPOINTMENT));
        directedMessageDTO.setData(bodyMap);
        directedMessageDTO.setImVisibleSetting(imMsgConfig.getCureReserveFollowUpAppointmentVisibleSetting());
        directedMessageDTO.setImRedDotReminderSetting(imMsgConfig.getCureReserveFollowUpAppointmentRedDotReminderSetting());
        return directedMessageDTO;
    }

    public List<String> getGroupMember(String groupId) {
        GroupMemberVO groupMembers = imMessageHandler.getGroupMembers(groupId);
        if (Objects.isNull(groupMembers)) {
            throw new BusinessException("获取群成员异常");
        }
        List<String> users = new ArrayList<>();
        GroupMemberInfoVO patientInfo = groupMembers.getPatientInfo();
        GroupMemberInfoVO assistantInfo = groupMembers.getAssistantInfo();
        List<GroupMemberInfoVO> doctorAssistantInfos = groupMembers.getDoctorAssistantInfos();
        if (Objects.nonNull(patientInfo)) {
            users.add(patientInfo.getUserId());
        }
        if (Objects.nonNull(assistantInfo)) {
            users.add(assistantInfo.getUserId());
        }
        if (CollectionUtil.isNotEmpty(doctorAssistantInfos)) {
            doctorAssistantInfos.forEach(doctorAssistant -> {
                users.add(doctorAssistant.getUserId());
            });
        }
        return users;
    }

    public DirectedMessageDTO getDirectedMessage(UserTypeEnum userType, Integer customMsgType, System50Msg system50Msg, String groupId) {
        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        directedMessageDTO.setMsgType(customMsgType);
        directedMessageDTO.setFromType(userType);
        directedMessageDTO.setTo(groupId);
        directedMessageDTO.setFrom(ReserveQueryPopConstant.EM_ADMIN);
        directedMessageDTO.setUsers(getGroupMember(groupId));
        directedMessageDTO.setData(JacksonUtils.beanToMap(system50Msg));
        return directedMessageDTO;
    }

    public DirectedMessageDTO getDirectedMessageAndExt(UserTypeEnum userType, Integer customMsgType, System50Msg system50Msg, String groupId) {
        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        directedMessageDTO.setMsgType(customMsgType);
        directedMessageDTO.setFromType(userType);
        directedMessageDTO.setTo(groupId);
        directedMessageDTO.setFrom(ReserveQueryPopConstant.EM_ADMIN);
        directedMessageDTO.setUsers(getGroupMember(groupId));
        Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
        bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.FOLLOW_UP_APPOINTMENT));
        directedMessageDTO.setData(bodyMap);
        directedMessageDTO.setImVisibleSetting(imMsgConfig.getCureReserveFollowUpAppointmentVisibleSetting());
        directedMessageDTO.setImRedDotReminderSetting(imMsgConfig.getCureReserveFollowUpAppointmentRedDotReminderSetting());
        return directedMessageDTO;
    }

}
