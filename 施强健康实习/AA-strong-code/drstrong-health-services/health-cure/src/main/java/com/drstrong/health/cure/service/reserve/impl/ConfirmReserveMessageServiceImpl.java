package com.drstrong.health.cure.service.reserve.impl;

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
 * @data 2023/8/25 10:42
 */
@Service
@Slf4j
public class ConfirmReserveMessageServiceImpl extends CureReserveMessageService implements InitializingBean {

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
            CustomMessagePatientDoctorDTO messageDTO = buildCustomMessagePatientDoctorDTO(cureReserveOrder,MsgTypeEnum.COMPLETE_OFFLINE_REGISTRATION.getBusinessType());
            imServiceApi.sendCustomMessageWithPatientDoctor(messageDTO);
            log.info("{}确认预约单发起消息卡片————》完成，推送入参：{}", AccountTypeEnum.getByValue(role).getDescription(), messageDTO);
        } catch (Exception e) {
            log.error("pushHandler error : {}", cureReserveOrder, e);
        }
    }

    @Override
    public void pushReserveWeChatMessage(CureReserveOrder cureReserveOrder) {
        if (Boolean.FALSE.equals(AccountTypeEnum.isPatient(UserUtil.getRole()))) {
            Map<String, Object> param = buildDefaultRequireReplyTemplateMsgBO(cureReserveOrder);
            param.put("content", String.format(reserveMessageProperties.getConfirmReserveMsg(), AccountTypeEnum.getPatientDescriptionByValue(UserUtil.getRole())));
            param.put("targetPage", String.format(reserveMessageProperties.getReserveOrderDetailPage(), cureReserveOrder.getId()));
            patientFeign.sendMessageNew(new TemplateMessageVO(reserveMessageProperties.getPlatformId(), reserveMessageProperties.getReserveSuccessMsgTemplateId(), JSON.toJSONString(param)));
        }
    }

    @Override
    public void afterPropertiesSet() {
        CureReserveMessageFactory.register(ReserveOperationEnum.RESERVE_CONFIRM.getValue(), this);
    }
}
