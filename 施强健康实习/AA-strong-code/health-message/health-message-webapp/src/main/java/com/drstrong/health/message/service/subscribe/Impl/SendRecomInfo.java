package com.drstrong.health.message.service.subscribe.Impl;

import com.drstrong.health.message.model.response.notice.RecomInfoMsg;
import com.drstrong.health.message.service.subscribe.ISubscribeMessageService;
import com.drstrong.health.message.service.weChat.ISubscribeNoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 发送处方生成订阅消息
 * 处方23小时未购即将失效通知订阅消息
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
@Service
@Slf4j
public class SendRecomInfo implements ISubscribeMessageService {

    @Autowired
    ISubscribeNoticeService subscribeNoticeService;

    @Override
    public void startProcessSubscribeMessage(String[] arr) {
        String doctorName = arr[1];
        String recomType = arr[2];
        String price = arr[3];
        String remark = arr[4];
        String page = arr[5];
        String openId = arr[6];
        RecomInfoMsg recomInfoMsg = RecomInfoMsg.builder()
                .doctorName(doctorName)
                .recomType(recomType)
                .price(price)
                .remark(remark)
                .build();
        recomInfoMsg.setOpenId(openId);
        recomInfoMsg.setTargetPage(page);
        subscribeNoticeService.subscribeNotice(recomInfoMsg);
    }
}
