package com.drstrong.health.message.service.subscribe.Impl;

import com.drstrong.health.message.model.response.notice.NewRecomInfoMsg;
import com.drstrong.health.message.model.response.notice.RecomInfoMsg;
import com.drstrong.health.message.service.subscribe.ISubscribeMessageService;
import com.drstrong.health.message.service.weChat.ISubscribeNoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 处方未购提醒 + 处方生成
 * @author wuheng
 */
@Service
@Slf4j
public class NewSendRecomInfo implements ISubscribeMessageService {

    @Autowired
    ISubscribeNoticeService subscribeNoticeService;

    @Override
    public void startProcessSubscribeMessage(String[] arr) {
        String doctorName = arr[1];
        String price = arr[2];
        String remark = arr[3];
        String page = arr[4];
        String openId = arr[5];
        NewRecomInfoMsg recomInfoMsg = NewRecomInfoMsg.builder()
                .doctorName(doctorName)
                .price(price)
                .remark(remark)
                .build();
        recomInfoMsg.setOpenId(openId);
        recomInfoMsg.setTargetPage(page);
        subscribeNoticeService.subscribeNotice(recomInfoMsg);
    }
}
