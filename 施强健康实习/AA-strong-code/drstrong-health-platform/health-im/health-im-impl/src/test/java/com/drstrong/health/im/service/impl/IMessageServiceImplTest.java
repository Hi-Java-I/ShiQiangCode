package com.drstrong.health.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.im.OfflineRegistrationMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.service.IMessageService;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Slf4j
class IMessageServiceImplTest {

    @Resource
    IMessageServiceImpl iMessageService;

    @Test
    void sendCmdMessage() {
        //发送im卡片消息
        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setFromType(UserTypeEnum.ASSISTANT);
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(MsgTypeEnum.INITIATE_OFFLINE_REGISTRATION.getBusinessType());
        messageDTO.setFrom("164783802351646");
        messageDTO.setData(new HashMap<>());
        CommonResponse<MsgVO> commonResponse = iMessageService.sendCustomMessage(messageDTO, null);
        log.info("sendCmdMessage :{}",commonResponse);
    }

    @Test
    void sendTextMessageToGroup() {
        CommonResponse<MsgVO>  commonResponse = iMessageService.sendTextMessageToGroup("a6032843","164783802351646","hello");

    }
}