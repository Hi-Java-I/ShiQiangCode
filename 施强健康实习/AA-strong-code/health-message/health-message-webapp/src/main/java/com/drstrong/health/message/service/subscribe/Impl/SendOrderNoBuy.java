package com.drstrong.health.message.service.subscribe.Impl;

import com.drstrong.health.message.model.response.notice.OrderNoBuyMsg;
import com.drstrong.health.message.service.subscribe.ISubscribeMessageService;
import com.drstrong.health.message.service.weChat.ISubscribeNoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 发送处方未购订阅消息
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
@Service
@Slf4j
public class SendOrderNoBuy implements ISubscribeMessageService {

    @Autowired
    ISubscribeNoticeService subscribeNoticeService;

    @Override
    public void startProcessSubscribeMessage(String[] arr) {
        String price = arr[1];
        String page = arr[2];
        String openId = arr[3];
        OrderNoBuyMsg orderNoBuyMsg = OrderNoBuyMsg.builder()
                .price(price)
                .build();
        orderNoBuyMsg.setOpenId(openId);
        orderNoBuyMsg.setTargetPage(page);
        subscribeNoticeService.subscribeNotice(orderNoBuyMsg);

    }
}
