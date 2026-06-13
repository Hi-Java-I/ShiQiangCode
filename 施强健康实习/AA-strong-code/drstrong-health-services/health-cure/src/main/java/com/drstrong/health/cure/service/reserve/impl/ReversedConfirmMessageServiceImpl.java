package com.drstrong.health.cure.service.reserve.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.RevisitAppointmentConfirmMessage;
import com.drstrong.health.common.im.System50Msg;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.constants.ReserveQueryPopConstant;
import com.drstrong.health.cure.dto.request.ReservedConfirmRequest;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.*;
import com.drstrong.health.cure.plus.BsPatientFeignPlus;
import com.drstrong.health.cure.plus.ImServicePlus;
import com.drstrong.health.cure.service.handler.ImMessageHandler;
import com.drstrong.health.cure.service.reserve.CureReserveMessageFactory;
import com.drstrong.health.cure.service.reserve.CureReserveMessageService;
import com.drstrong.health.cure.util.DateStrUtil;
import com.drstrong.health.cure.util.ImMsgSettingUtil;
import com.drstrong.health.cure.util.JacksonUtils;
import com.drstrong.health.cure.util.PropertiesHolderUtils;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageAndExtDTO;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.PrivateGroupVO;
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
public class ReversedConfirmMessageServiceImpl extends CureReserveMessageService implements InitializingBean {

    @Autowired
    ImMessageHandler imMessageHandler;

    @Autowired
    ImServicePlus imServicePlus;

    @Value("${cure.reversed.confirm.underLineDesc:修改复诊日期，重新生成复诊预约单}")
    private String underLineDesc;

    @Value("${cure.msg.reversed.not.consultation:设置为无需复诊，请关注病情如有问题及时复诊。}")
    private String msgReversedNotConsultation;

    // key是AccountTypeEnum角色类型 value是ImGroupTypeEnum群聊类型
    @Value(("${msg.send.im.card.reversed.confirm.config:{\"1\":2,\"2\":0,\"3\":2,\"4\":2}}"))
    private String sendImCardReversedConfirm;

    @Resource
    private BsPatientFeignPlus bsPatientFeignPlus;

    @Resource
    private ImMsgSettingUtil imMsgSettingUtil;

    @Override
    public void pushReserveIMCard(CureReserveOrder cureReserveOrder) {
        //确认人
        Integer role = Objects.isNull(cureReserveOrder.getRole()) ? UserUtil.getRole() : cureReserveOrder.getRole();
        AccountTypeEnum accountTypeEnum = AccountTypeEnum.getByValue(role);
        UserTypeEnum userType = null;
        if (Objects.equals(accountTypeEnum, AccountTypeEnum.DOCTOR)) {
            userType = UserTypeEnum.DOCTOR;
        } else if (Objects.equals(accountTypeEnum, AccountTypeEnum.PATIENT)) {
            userType = UserTypeEnum.PATIENT;
        } else if (Objects.equals(accountTypeEnum, AccountTypeEnum.ASSISTANT)) {
            userType = UserTypeEnum.ASSISTANT;
        } else if (Objects.equals(accountTypeEnum, AccountTypeEnum.DOCTOR_ASSISTANT)) {
            userType = UserTypeEnum.DOCTOR_ASSISTANT;
        } else {
            return;
        }
        Long from = Objects.isNull(cureReserveOrder.getUcUserId()) ? UserUtil.getUserId() : cureReserveOrder.getUcUserId();
        log.info("ReversedConfirmMessageServiceImpl[]pushReserveIMCard[]cureReserveOrder:{}", cureReserveOrder);
        try {
            Integer msgType = null;
            Integer customMsgType = null;
            System50Msg system50Msg = new System50Msg();
            Boolean showUnderLineDesc = Boolean.FALSE;
            // 29020:生成复诊预约单（双方都确认）.29021:待医生确认复诊预约单.29022:待患者确认复诊预约单
            // 50603:（系统消息）医生不同意预约单.50604:（系统消息）患者不同意预约单
            // 预约状态 0：待确认 1：已完成  2：已取消 3：待接诊 4：待开方 6：已失效 7：已过期
            // 获取群组id
            ReserveStateEnum reserveState = ReserveStateEnum.getReserveStateEnum(cureReserveOrder.getReserveState());

            // 判断是否从智能体确认：患者从智能体确认修改复诊日期时，推送到私聊群
            boolean isFromAi = Objects.equals(cureReserveOrder.getConfirmInAI(), YesNoEnum.YES.getValue()) || Objects.equals(cureReserveOrder.getSourceFlagAi(), YesNoEnum.YES.getValue());
            boolean isPatientConfirm = Objects.equals(accountTypeEnum, AccountTypeEnum.PATIENT);
            String groupId = null;

            if (isFromAi && isPatientConfirm) {
                // 患者从智能体确认，推送到私聊群
                PatientGroupChatIdDTO privateGroupInfo = imServicePlus.getPatientGroupChatIdByGroupType(
                        cureReserveOrder.getUcPatientId(),
                        cureReserveOrder.getUcDoctorId(),
                        ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                if (privateGroupInfo != null && privateGroupInfo.getPrivateGroupId() != null) {
                    groupId = privateGroupInfo.getPrivateGroupId();
                    log.info("患者从智能体确认修改复诊日期，使用私聊群ID：{}", groupId);
                }
            }

            // 如果不是从智能体确认，使用原配置逻辑
            if (groupId == null) {
                groupId = getGroupId(sendImCardReversedConfirm, cureReserveOrder.getCreatedAccountType(),
                        cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId());
                log.info("使用原配置获取群聊id：{}", groupId);
            }
            boolean daSystemFlag = false;
            if (reserveState != null) {
                switch (reserveState) {
                    case TO_BE_CONTACTED:
                        //待医生确定的卡片
                        msgType = MsgTypeEnum.REVISIT_APPOINTMENT_DOCTOR_TODO.getBusinessType();
                        //等待医生确认复诊日期
                        customMsgType = MsgTypeEnum.RESERVED_DOCTOR_TO_CONFIRM.getBusinessType();
                        system50Msg.setToPatient(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-doctor-to-confirm.patient"));
                        system50Msg.setToDoctor(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-doctor-to-confirm.doctor"));
                        system50Msg.setToBd(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-doctor-to-confirm.bd"));
                        system50Msg.setToDa(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-doctor-to-confirm.da"));
                        break;
                    case MODIFY:
                        //待患者确定的卡片
                        msgType = MsgTypeEnum.REVISIT_APPOINTMENT_PATIENT_TODO.getBusinessType();
                        customMsgType = MsgTypeEnum.RESERVED_PATIENT_TO_CONFIRM.getBusinessType();
                        system50Msg.setToPatient(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.patient"));
                        system50Msg.setToDoctor(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.doctor"));
                        system50Msg.setToBd(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.bd"));
                        system50Msg.setToDa(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.da"));
                        break;
                    case TO_CONSULT:
                        msgType = MsgTypeEnum.REVISIT_APPOINTMENT_CONFIRM.getBusinessType();
                        // 待就诊卡片由医生助手系统发送
                        daSystemFlag = true;
                        // 如果当前修改人是BD或健管，卡片下方新增文案“修改复诊日期，重新生成复诊预约单”
                        if (Objects.nonNull(cureReserveOrder.getDaOperatorType()) && Objects.equals(cureReserveOrder.getDaOperatorType(), ReserveDaOperationEnum.TO_UPDATE_CONTACTED.getValue())) {
                            showUnderLineDesc = Boolean.TRUE;
                        }
                        break;
                    case INVALID:
                        if (Objects.equals(CureConfirmTypeEnum.NOT_AGREE.getValue(), cureReserveOrder.getDoctorConfirmType())) {
                            // 医生不同意该复诊日期
                            customMsgType = MsgTypeEnum.RESERVED_DOCTOR_REFUSE.getBusinessType();
                            system50Msg.setToPatient(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-doctor-refuse.patient"));
                            system50Msg.setToDoctor(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-doctor-refuse.doctor"));
                            system50Msg.setToBd(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-doctor-refuse.bd"));
                            system50Msg.setToDa(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-doctor-refuse.da"));
                        } else if (Objects.equals(CureConfirmTypeEnum.NOT_AGREE.getValue(), cureReserveOrder.getPatientConfirmType())) {
                            customMsgType = MsgTypeEnum.RESERVED_PATIENT_REFUSE.getBusinessType();
                            system50Msg.setToPatient(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-refuse.patient"));
                            system50Msg.setToDoctor(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-refuse.doctor"));
                            system50Msg.setToBd(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-refuse.bd"));
                            system50Msg.setToDa(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-refuse.da"));
                        }
                        break;
                    case CANCELLED:
                        customMsgType = MsgTypeEnum.RESERVED_NEED_NOT_CONSULTATION.getBusinessType();
                        system50Msg.setToPatient(msgReversedNotConsultation);
                        system50Msg.setToDoctor(msgReversedNotConsultation);
                        system50Msg.setToBd(msgReversedNotConsultation);
                        system50Msg.setToDa(msgReversedNotConsultation);
                        break;
                    default:
                        break;
                }
            }

            log.info("ReversedConfirmMessageServiceImpl[]pushReserveIMCard[]cureReserveOrder:{} msgType:{} groupId:{} customMsgType:{} system50Msg:{}",
                    cureReserveOrder, msgType, groupId, customMsgType, system50Msg);
            if (Objects.nonNull(groupId) && Objects.nonNull(msgType)) {
                //获取群成员
                List<String> groupMember = getGroupMember(groupId);
                RevisitAppointmentConfirmMessage messageDTO = buildCustomMessageByRevisitAppointmentConfirmMessage(cureReserveOrder, msgType);
                //如果是健管或BD操作，记录文案
                if (Objects.equals(showUnderLineDesc, Boolean.TRUE)) {
                    messageDTO.setUnderLineDesc(underLineDesc);
                }
                boolean isDoctoer = cureReserveOrder.getCreatedAccountType().equals(AccountTypeEnum.DOCTOR.getValue());
                if (daSystemFlag) {
                    dealSendCarFlag(userType, msgType, groupId, groupMember, messageDTO, isDoctoer);
                } else {
                    delaSendCardNoFlag(userType, from, msgType, groupId, groupMember, messageDTO, isDoctoer);
                }
                log.info("{}发送复诊预约日期同意卡片————》完成，推送入参：{}", AccountTypeEnum.getByValue(role).getDescription(), messageDTO);
            }
            // 已失效，走系统消息
            if (Objects.nonNull(groupId) && Objects.nonNull(customMsgType)) {
                //处理消息
                dealSendSystemMsg(userType, customMsgType, system50Msg, groupId, cureReserveOrder.getCreatedAccountType());
                log.info("{}发送复诊预约日期不同意系统消息————》完成，推送入参群组:{} 类型：{} 入参：{}", AccountTypeEnum.getByValue(role).getDescription(), groupId, customMsgType, system50Msg);
            }
        } catch (Exception e) {
            log.error("pushHandler error : {}", cureReserveOrder, e);
        }
    }

    private void dealSendSystemMsg(UserTypeEnum userType, Integer customMsgType, System50Msg system50Msg, String groupId, Integer createdAccountType) {
        if (MsgTypeEnum.RESERVED_PATIENT_REFUSE.getBusinessType().equals(customMsgType)){
            log.info("患者不同意日期,不发送三方群消息");
            return;
        }
        //无需复诊-发送定向消息
        if (MsgTypeEnum.RESERVED_NEED_NOT_CONSULTATION.getBusinessType().equals(customMsgType)) {
            imMessageHandler.sendDirectedMessage(getDirectedMessageAndExt(userType, customMsgType, system50Msg, groupId));
        }
        //发送消息
        if (!MsgTypeEnum.RESERVED_NEED_NOT_CONSULTATION.getBusinessType().equals(customMsgType)) {
            Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
            bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.FOLLOW_UP_APPOINTMENT));
            CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                    .groupId(groupId)
                    .msgType(String.valueOf(customMsgType))
                    .bodyMap(bodyMap)
                    .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.FOLLOW_UP_APPOINTMENT))
                    .build();
            imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
        }
    }

    private void delaSendCardNoFlag(UserTypeEnum userType, Long from, Integer msgType, String groupId, List<String> groupMember, RevisitAppointmentConfirmMessage messageDTO, boolean isDoctoer) {
        //如果创建人是医生-发送定向消息，不让医生看到
        if (isDoctoer) {
            imMessageHandler.sendDirectedMessage(getDirectedMessageAndExtDTO(null, from, null, msgType, userType, messageDTO, groupId, groupMember));
        } else {
            // 待就诊卡片由医生助手系统发送
            imMessageHandler.sendMessageAndExtWithGroupId(userType, from.toString(), groupId, msgType, messageDTO, ImMsgSettingUtil.ConfigType.FOLLOW_UP_APPOINTMENT);
        }
    }

    private void dealSendCarFlag(UserTypeEnum userType, Integer msgType, String groupId, List<String> groupMember, RevisitAppointmentConfirmMessage messageDTO, boolean isDoctoer) {
        //如果创建人是医生-发送定向消息，不让医生看到
        if (isDoctoer) {
            imMessageHandler.sendDirectedMessage(getDirectedMessageAndExtDTO(ReserveQueryPopConstant.EM_DOCTOR_ASSISTANT_ADMIN, null, null, msgType, userType, messageDTO, groupId, groupMember));
        } else {
            // 待就诊卡片由医生助手系统发送
            imMessageHandler.sendCustomMessageAndExtByDoctorAssistant(groupId, msgType, messageDTO, ImMsgSettingUtil.ConfigType.FOLLOW_UP_APPOINTMENT);
        }
    }

    @Override
    public void pushReserveWeChatMessage(CureReserveOrder cureReserveOrder) {
        //发送公众号
        handlOfficialReminders(cureReserveOrder);
    }

    private void handlOfficialReminders(CureReserveOrder cureReserveOrder) {
        if (ReserveStateEnum.TO_CONSULT.getValue() == cureReserveOrder.getReserveState()
                && CureReserveConstant.REVISIT_TYPE_OFFLINE.equals(cureReserveOrder.getRevisitType())) {
            if (!DateStrUtil.isMoreThanOrSevenDaysAgo(cureReserveOrder.getReserveDate())) {
                log.info("推送公众号消息入参ucDoctorId：{},ucPatientId：{},reserveDate：{}", cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId(), DateUtil.format(cureReserveOrder.getReserveDate(), DatePattern.NORM_DATE_PATTERN));
                bsPatientFeignPlus.sendPatientofficialAccountMessage(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId(), DateUtil.format(cureReserveOrder.getReserveDate(), DatePattern.NORM_DATE_PATTERN), cureReserveOrder.getId());
            }
        }
    }

    @Override
    public void afterPropertiesSet() {
        CureReserveMessageFactory.register(ReserveOperationEnum.RESERVE_CONFIRM_DATE.getValue(), this);
        CureReserveMessageFactory.register(ReserveOperationEnum.RESERVE_UN_CONFIRM_DATE.getValue(), this);
        CureReserveMessageFactory.register(ReserveOperationEnum.CANCEL_OR_UPDATE_CONFIRM_DATE.getValue(), this);
        CureReserveMessageFactory.register(ReserveOperationEnum.SETTING_NONEED_CONFIRM.getValue(), this);
        CureReserveMessageFactory.register(ReserveOperationEnum.CANCEL_CONFIRM_DATE.getValue(), this);
        CureReserveMessageFactory.register(ReserveOperationEnum.UPDATE_CONFIRM_DATE.getValue(), this);
    }

}
