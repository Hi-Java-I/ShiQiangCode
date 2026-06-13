package com.drstrong.health.message.service.subscribe.Impl;

import com.drstrong.health.message.model.response.notice.AppointmentCancellationMsg;
import com.drstrong.health.message.service.subscribe.ISubscribeMessageService;
import com.drstrong.health.message.service.weChat.ISubscribeNoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 发送取消预约订阅消息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/4/9
 */
@Service
@Slf4j
public class AppointmentCancellation implements ISubscribeMessageService {

    @Autowired
    ISubscribeNoticeService subscribeNoticeService;

    @Override
    public void startProcessSubscribeMessage(String[] arr) {
        String doctorName = arr[1];
        String reserveDate = arr[2];
        String page = arr[3];
        String openId = arr[4];
        AppointmentCancellationMsg appointmentCancellationMsg = AppointmentCancellationMsg.builder()
                .doctorName(doctorName)
                .reserveDate(reserveDate)
                .build();
        appointmentCancellationMsg.setTargetPage(page);
        appointmentCancellationMsg.setOpenId(openId);
        subscribeNoticeService.subscribeNotice(appointmentCancellationMsg);
    }
}
