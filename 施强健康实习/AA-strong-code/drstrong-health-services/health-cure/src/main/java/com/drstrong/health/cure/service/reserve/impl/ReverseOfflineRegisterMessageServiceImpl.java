package com.drstrong.health.cure.service.reserve.impl;

import cn.hutool.core.collection.CollectionUtil;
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
import com.drstrong.health.cure.util.JacksonUtils;
import com.drstrong.health.cure.util.PropertiesHolderUtils;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/8/25 9:38
 */
@Service
@Slf4j
public class ReverseOfflineRegisterMessageServiceImpl extends CureReserveMessageService implements InitializingBean {

    @Autowired
    ImMessageHandler imMessageHandler;

    @Autowired
    ImServicePlus imServicePlus;

    @Resource
    private BsPatientFeignPlus bsPatientFeignPlus;

    @Value(("${msg.switch.control:true}"))
    boolean msgSwitchControl;

    // key是AccountTypeEnum角色类型 value是ImGroupTypeEnum群聊类型
    @Value(("${msg.send.im.card.reverse.offline.register.config:{\"1\":2,\"3\":2,\"4\":2}}"))
    private String sendImCardReverseOfflineRegister;

    @Override
    public void pushReserveIMCard(CureReserveOrder cureReserveOrder) {
        /**
         * 患者发起预约挂号时：发送 29020  患者身份发送 待医生确认复诊预约单  REVISIT_APPOINTMENT_CONFIRM
         * BD发起预约挂号时：发送 29021  BD身份发送 待医生确认复诊预约单  REVISIT_APPOINTMENT_DOCTOR_TODO 系统发送 50601 RESERVED_DOCTOR_TO_CONFIRM 待医生确认预约单
         * 健管发起预约挂号时：发送 29020  健管身份发送 确认复诊日期  REVISIT_APPOINTMENT_CONFIRM
         */
        Long userId = cureReserveOrder.getCreatedBy();
        Integer role = cureReserveOrder.getCreatedAccountType();
        AccountTypeEnum account = AccountTypeEnum.getByValue(role);
        MsgTypeEnum msgType = null;
        UserTypeEnum userType = null;
        RevisitAppointmentConfirmMessage messageDTO = null;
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
            case ASSISTANT:
                // 设置卡片消息参数
                msgType = msgSwitchControl ? MsgTypeEnum.REVISIT_APPOINTMENT_PATIENT_TODO_BD : null;
                userType = UserTypeEnum.ASSISTANT;

                // 设置系统消息参数
                systemMsgType = msgSwitchControl ? MsgTypeEnum.RESERVED_PATIENT_TO_CONFIRM_BD : null;
//                system50Msg.setToPatient(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-doctor-to-confirm.patient"));
                system50Msg.setToDoctor(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.doctor"));
                system50Msg.setToBd(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.bd"));
                system50Msg.setToDa(PropertiesHolderUtils.getPropertyFromImMsg("msg.reversed-patient-to-confirm.da"));

                break;
            case DOCTOR_ASSISTANT:
                // 设置卡片消息参数
                userType = UserTypeEnum.DOCTOR_ASSISTANT;
                msgType = MsgTypeEnum.REVISIT_APPOINTMENT_CONFIRM;
                daSystemFlag = true;
                break;
            default:
                throw new BusinessException("暂不支持该角色发起预约");
        }
        // 获取角色配置的群聊类型
        String groupId = getGroupId(sendImCardReverseOfflineRegister, account.getValue(), cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId());
        log.info("获取群聊id：{}", groupId);
        if (msgType != null && Objects.nonNull(groupId)) {
            messageDTO = buildCustomMessageByRevisitAppointmentConfirmMessage(cureReserveOrder, msgType.getBusinessType());
            if (daSystemFlag) {
                // 待就诊卡片由医生助手系统发送
                imMessageHandler.sendCustomMessageByDoctorAssistant(groupId, msgType.getBusinessType(), messageDTO);
            } else {
                imMessageHandler.sendMessageWithGroupId(userType, userId.toString(), groupId, msgType.getBusinessType(), messageDTO);
            }
            log.info("{}发起线下预约挂号————》完成，推送入参 msgType：{}, messageDTO={}", account.getDescription(), msgType, messageDTO);
        }
        // 发送系统卡片
        if (Objects.nonNull(groupId) && systemMsgType != null) {
            imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, systemMsgType.getBusinessType(), system50Msg);
            log.info("{}补充门诊病历发送系统消息————》完成，推送入参群组:{} 类型：{} 入参：{}", AccountTypeEnum.getByValue(role).getDescription(), groupId, systemMsgType, system50Msg);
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
        CureReserveMessageFactory.register(ReserveOperationEnum.RESERVE_OFFLINE_REGISTER.getValue(), this);
    }

}
