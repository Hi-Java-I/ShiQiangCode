package com.drstrong.health.message.mq.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.message.mq.service.NoticeMqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 事件中心回调Controller
 * 各种消息通知
 *
 * @author zws
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/notice")
public class NoticeMqController {

    @Autowired
    private NoticeMqService noticeMqService;

    /**
     * 通知消息存储处理
     */
    @PostMapping(value = "/doctor/send")
    public void doctorNoticeSend(@RequestBody BaseMessage message) {
        log.info("【{}】---【事件中心回调】---【通知存储处理】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        noticeMqService.doctorNoticeSend(message);
    }


}
