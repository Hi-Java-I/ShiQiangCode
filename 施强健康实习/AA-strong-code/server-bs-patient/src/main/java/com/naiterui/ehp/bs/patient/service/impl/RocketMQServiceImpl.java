package com.naiterui.ehp.bs.patient.service.impl;

import com.naiterui.ehp.bs.patient.service.IRocketMQService;
import com.naiterui.ehp.bs.patient.vo.dto.mq.MessageRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RocketMQServiceImpl implements IRocketMQService {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Override
    public boolean sendMessage(MessageRequest messageRequest) {
        rocketMQTemplate.convertAndSend(messageRequest.getTopic() + ":" + messageRequest.getTag(), messageRequest.getMessage());
        return true;
    }

}