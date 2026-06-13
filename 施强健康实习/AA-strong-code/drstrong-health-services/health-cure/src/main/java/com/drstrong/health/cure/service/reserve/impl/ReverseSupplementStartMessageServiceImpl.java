package com.drstrong.health.cure.service.reserve.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.RevisitAppointmentConfirmMessage;
import com.drstrong.health.common.im.System50Msg;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.constants.ReserveQueryPopConstant;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.ReserveOperationEnum;
import com.drstrong.health.cure.enums.ReserveStateEnum;
import com.drstrong.health.cure.plus.BsPatientFeignPlus;
import com.drstrong.health.cure.plus.ImServicePlus;
import com.drstrong.health.cure.service.handler.ImMessageHandler;
import com.drstrong.health.cure.service.reserve.CureReserveMessageFactory;
import com.drstrong.health.cure.service.reserve.CureReserveMessageService;
import com.drstrong.health.cure.util.DateStrUtil;
import com.drstrong.health.cure.util.PropertiesHolderUtils;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/8/25 9:38
 */
@Service
@Slf4j
public class ReverseSupplementStartMessageServiceImpl extends CureReserveMessageService implements InitializingBean {

    @Autowired
    ImMessageHandler imMessageHandler;

    @Autowired
    ImServicePlus imServicePlus;

    @Resource
    private BsPatientFeignPlus bsPatientFeignPlus;

    @Value(("${msg.switch.control:true}"))
    boolean msgSwitchControl;

    // key是AccountTypeEnum角色类型 value是ImGroupTypeEnum群聊类型
    @Value(("${msg.send.im.card.reverse.supplement.start.config:{\"1\":2,\"2\":0,\"3\":2,\"4\":2}}"))
    private String sendImCardReverseSupplementStart;

    @Override
    public void pushReserveIMCard(CureReserveOrder cureReserveOrder) {
        /**
         * 患者补充门诊病历时：发送 29020  患者身份发送 确认复诊日期  REVISIT_APPOINTMENT_CONFIRM
         * 医生补充门诊病历时：发送 29023  医生身份发送 待患者确认复诊日期  REVISIT_APPOINTMENT_PATIENT_TODO_EMR 系统发送 50602 RESERVED_PATIENT_TO_CONFIRM 待患者确认预约单
         * BD补充门诊病历时：发送 29021  BD身份发送 待医生确认复诊预约单  REVISIT_APPOINTMENT_DOCTOR_TODO 系统发送 50601 RESERVED_DOCTOR_TO_CONFIRM 待医生确认预约单
         * 健管补充门诊病历时：发送 29020  健管身份发送 确认复诊日期  REVISIT_APPOINTMENT_CONFIRM
         */
        Long userId = cureReserveOrder.getCreatedBy();
        Integer role = cureReserveOrder.getCreatedAccountType();
        AccountTypeEnum account = AccountTypeEnum.getByValue(role);
        MsgTypeEnum msgType = null;
        RevisitAppointmentConfirmMessage messageDTO = null;
        UserTypeEnum userType = null;
        MsgTypeEnum systemMsgType = null;
        System50Msg system50Msg = new System50Msg();
        boolean daSystemFlag = false;
        switch (account) {
            case PATIENT:
                // 设置卡片消息参数
                msgType = MsgTypeEnum.REVISIT_APPOINTMENT_CONFIRM;
                userType = UserTypeEnum.PATIENT;
                daSystemFlag = true;
                break;
            case DOCTOR:
                if (Objects.equals(cureReserveOrder.getReserveState(), ReserveStateEnum.TO_CONSULT.getValue())){
                    // 设置卡片消息参数
                    msgType = MsgTypeEnum.REVISIT_APPOINTMENT_CONFIRM;
                    userType = UserTypeEnum.DOCTOR_ASSISTANT;
                    daSystemFlag = true;
                }else {
                    // 设置卡片消息参数
                    msgType = MsgTypeEnum.REVISIT_APPOINTMENT_PATIENT_TODO_EMR;
                    userType = UserTypeEnum.DOCTOR;

                    // 设置系统消息参数
                    systemMsgType = MsgTypeEnum.RESERVED_PATIENT_TO_CONFIRM;
                    system50Msg.setToPatient(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.patient"));
                    system50Msg.setToDoctor(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.doctor"));
                    system50Msg.setToBd(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.bd"));
                    system50Msg.setToDa(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.da"));
                }

                break;
            case ASSISTANT:
                if (Objects.equals(cureReserveOrder.getReserveState(), ReserveStateEnum.TO_CONSULT.getValue())){
                    // 设置卡片消息参数
                    msgType = MsgTypeEnum.REVISIT_APPOINTMENT_CONFIRM;
                    userType = UserTypeEnum.DOCTOR_ASSISTANT;
                    daSystemFlag = true;
                }else {
                    // 设置卡片消息参数
                    msgType = msgSwitchControl ? MsgTypeEnum.REVISIT_APPOINTMENT_PATIENT_TODO_BD : null;
                    userType = UserTypeEnum.ASSISTANT;

                    // 设置系统消息参数
                    systemMsgType = msgSwitchControl ? MsgTypeEnum.RESERVED_PATIENT_TO_CONFIRM_BD : null;
//                system50Msg.setToPatient(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-doctor-to-confirm.patient"));
                    system50Msg.setToDoctor(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.doctor"));
                    system50Msg.setToBd(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.bd"));
                    system50Msg.setToDa(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.da"));
                }

                break;
            case DOCTOR_ASSISTANT:
                // 设置卡片消息参数
                msgType = MsgTypeEnum.REVISIT_APPOINTMENT_CONFIRM;
                userType = UserTypeEnum.DOCTOR_ASSISTANT;
                daSystemFlag = true;
                break;
            default:
                throw new BusinessException("暂不支持该角色发起预约");
        }
        // 获取角色配置的群聊类型
        String groupId = getGroupId(sendImCardReverseSupplementStart, account.getValue(), cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId());
        log.info("获取群聊id：{}", groupId);
        // 发送卡片消息
        if (msgType != null && Objects.nonNull(groupId)) {
            messageDTO = buildCustomMessageByRevisitAppointmentConfirmMessage(cureReserveOrder, msgType.getBusinessType());
            if (daSystemFlag) {
                // 待就诊卡片由医生助手系统发送
                dealSendCarFlag(userType, msgType.getBusinessType(), groupId, messageDTO, UserTypeEnum.PATIENT.equals(userType));
            } else {
                imMessageHandler.sendMessageWithGroupId(userType, userId.toString(), groupId, msgType.getBusinessType(), messageDTO);
            }
            log.info("{}补充门诊病历发送卡片消息————》完成，推送入参 msgType：{}, messageDTO={}", account.getDescription(), msgType, messageDTO);
        }

        // 发送系统卡片
        if (Objects.nonNull(groupId) && systemMsgType != null) {
            //处理系统消息
            dealSendSystemMsg(role, userType, systemMsgType, system50Msg, groupId);
            log.info("{}补充门诊病历发送系统消息————》完成，推送入参群组:{} 类型：{} 入参：{}", AccountTypeEnum.getByValue(role).getDescription(), groupId, systemMsgType, system50Msg);
        }
    }

    private void dealSendSystemMsg(Integer role, UserTypeEnum userType, MsgTypeEnum systemMsgType, System50Msg system50Msg, String groupId) {
        if (AccountTypeEnum.DOCTOR.getValue().equals(role)) {
            imMessageHandler.sendDirectedMessage(getDirectedMessage(userType, systemMsgType.getBusinessType(), system50Msg, groupId));
        } else {
            imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, systemMsgType.getBusinessType(), system50Msg);
        }
    }

    private void dealSendCarFlag(UserTypeEnum userType, Integer msgType, String groupId, RevisitAppointmentConfirmMessage messageDTO, boolean isPatent) {
        //如果创建人是患者-发送定向消息，不让医生看到
        if (isPatent) {
            imMessageHandler.sendDirectedMessage(getDirectedMessageDTO(ReserveQueryPopConstant.EM_DOCTOR_ASSISTANT_ADMIN,null,null, msgType, userType, messageDTO, groupId, getGroupMember(groupId)));
        } else {
            // 待就诊卡片由医生助手系统发送
            imMessageHandler.sendCustomMessageByDoctorAssistant(groupId, msgType, messageDTO);
        }
    }

    @Override
    public void pushReserveWeChatMessage(CureReserveOrder cureReserveOrder) {
        // 门诊预约就诊+预约日期小于七天时，推送公众号消息
        if (ReserveStateEnum.TO_CONSULT.getValue() == cureReserveOrder.getReserveState() && CureReserveConstant.REVISIT_TYPE_OFFLINE.equals(cureReserveOrder.getRevisitType())) {
            if (!DateStrUtil.isMoreThanOrSevenDaysAgo(cureReserveOrder.getReserveDate())) {
                log.info("推送公众号消息入参ucDoctorId：{},ucPatientId：{},reserveDate：{}", cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId(), DateUtil.format(cureReserveOrder.getReserveDate(), DatePattern.NORM_DATE_PATTERN));
                bsPatientFeignPlus.sendPatientofficialAccountMessage(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId(), DateUtil.format(cureReserveOrder.getReserveDate(), DatePattern.NORM_DATE_PATTERN), cureReserveOrder.getId());
            }
        }
    }

    @Override
    public void afterPropertiesSet() {
        CureReserveMessageFactory.register(ReserveOperationEnum.RESERVE_SUPPLEMENT_START_RESERVE.getValue(), this);
    }

}
