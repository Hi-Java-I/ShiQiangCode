package com.drstrong.health.cure.service.reserve.impl;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.ReserveOperationEnum;
import com.drstrong.health.cure.plus.PatientFeignPlus;
import com.drstrong.health.cure.service.reserve.CureReserveMessageFactory;
import com.drstrong.health.cure.service.reserve.CureReserveMessageService;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/8/25 9:38
 */
@Service
@Slf4j
public class CancelReserveMessageServiceImpl extends CureReserveMessageService implements InitializingBean {
    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private ReserveMessageProperties reserveMessageProperties;

    @Resource
    private PatientFeignPlus patientFeign;

    @Override
    public void pushReserveIMCard(CureReserveOrder cureReserveOrder) {
        Integer role = UserUtil.getRole();
        try {
            CustomMessagePatientDoctorDTO messageDTO = buildCustomMessagePatientDoctorDTO(cureReserveOrder, MsgTypeEnum.CANCEL_CURE_RESERVE.getBusinessType());
            imServiceApi.sendCustomMessageWithPatientDoctor(messageDTO);
            log.info("{}取消预约单发起消息卡片————》完成，推送入参：{}", AccountTypeEnum.getByValue(role).getDescription(), messageDTO);
        } catch (Exception e) {
            log.error("pushHandler error : {}", cureReserveOrder, e);
        }
    }

    @Override
    public void pushReserveWeChatMessage(CureReserveOrder cureReserveOrder) {
        Integer role = UserUtil.getRole();
        Map<String, Object> paramMap = buildDefaultRequireReplyTemplateMsgBO(cureReserveOrder);
        if (Boolean.FALSE.equals(AccountTypeEnum.isPatient(role))) {
            String content = AccountTypeEnum.isAssistant(role) ? AccountTypeEnum.DOCTOR_ASSISTANT.getDescription() : AccountTypeEnum.getByValue(role).getDescription();
            paramMap.put("content", String.format(reserveMessageProperties.getCancelReserveMsg(), content));
        }
        paramMap.put("targetPage", String.format(reserveMessageProperties.getReserveOrderDetailPage(), cureReserveOrder.getId()));
        patientFeign.sendMessageNew(new TemplateMessageVO(reserveMessageProperties.getPlatformId(), reserveMessageProperties.getReserveCancelMsgTemplateId(), JSON.toJSONString(paramMap)));

    }

    @Override
    public void afterPropertiesSet() {
        CureReserveMessageFactory.register(ReserveOperationEnum.RESERVE_CANCEL.getValue(), this);
        CureReserveMessageFactory.register(ReserveOperationEnum.RESERVE_NOT_CONSULT.getValue(), this);
    }
}
