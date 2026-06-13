package com.drstrong.health.eventcenter.feign.message;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.ImMsgAiMqMsg;
import com.drstrong.health.common.mq.MessageAIChatRecordEventMqMsg;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@FeignClient(name = ServiceNameConstants.MESSAGE, url = "${feign.url.message}")
public interface MessageFeignClient {

    @PostMapping(value = "/inner/mq/message/systemAlarmCron")
    void systemAlarmCron(@RequestBody BaseMessage baseMessage);

    @PostMapping(value = "/inner/mq/message/wholeProcessAlarm")
    void wholeProcessAlarm(@RequestBody BaseMessage message);

    @PostMapping(value = "/inner/mq/message/orderSend")
    void orderSend(@RequestBody BaseMessage baseMessage);

    @PostMapping(value = "/inner/mq/message/smsDelay")
    void smsDelay(@RequestBody BaseMessage baseMessage);

    @PostMapping(value = "/inner/mq/message/smsSend")
    void smsSend(@RequestBody BaseMessage baseMessage);

    @PostMapping(value = "/inner/mq/message/subscribeSend")
    void subscribeSend(@RequestBody BaseMessage baseMessage);

    @PostMapping(value = "/inner/mq/notice/doctor/send")
    void doctorNoticeSend(@RequestBody BaseMessage baseMessage);

    @PostMapping(value = "/inner/mq/message/imMsgAssistantAi")
    Result<Void> handleImMsgAssistantAi(@RequestBody ImMsgAiMqMsg imMsgAiMqMsg);

    @PostMapping(value = "/inner/mq/message/aiMsgBurialPoint")
    Result<Void> aiMsgBurialPoint(@RequestBody MessageAIChatRecordEventMqMsg imMsgAiMqMsg);
}
