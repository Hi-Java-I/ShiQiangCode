package com.naiterui.ehp.bs.patient.service;


import com.naiterui.ehp.bs.patient.vo.dto.mq.MessageRequest;


public interface IRocketMQService {

    boolean sendMessage(MessageRequest messageRequest);

}
