package com.drstrong.health.message.service.subscribe.Impl;

import com.drstrong.health.message.model.response.notice.OutlineMsg;
import com.drstrong.health.message.service.subscribe.ISubscribeMessageService;
import com.drstrong.health.message.service.weChat.ISubscribeNoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 发送默认订阅消息
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
@Service
@Slf4j
public class SendOutLine implements ISubscribeMessageService {

    @Autowired
    ISubscribeNoticeService subscribeNoticeService;

    @Override
    public void startProcessSubscribeMessage(String[] arr) {
        String consultMsg = arr[1];
        String doctorName = arr[2];
        String page = arr[3];
        String openId = arr[4];
        OutlineMsg outlineMsg = OutlineMsg.builder()
                .consultMsg(consultMsg)
                .doctorName(doctorName)
                .build();
        outlineMsg.setOpenId(openId);
        outlineMsg.setTargetPage(page);
        subscribeNoticeService.subscribeNotice(outlineMsg);

    }
}
