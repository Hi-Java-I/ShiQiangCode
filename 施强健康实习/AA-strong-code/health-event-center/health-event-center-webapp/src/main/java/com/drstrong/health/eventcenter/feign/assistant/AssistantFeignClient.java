package com.drstrong.health.eventcenter.feign.assistant;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.ApprovalProcessMqMsg;
import com.drstrong.health.common.mq.AssistantNoticeMqMsg;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.BdPatientInfoMqMsg;
import com.drstrong.health.common.uaa.UserMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@FeignClient(name = ServiceNameConstants.ASSISTANT, url = "${feign.url.assistant}")
public interface AssistantFeignClient {

    @PostMapping(value = "/inner/mq/assistant/logoutNotification")
    void logoutNotification(@RequestBody UserMessage userMessage);

    @PostMapping(value = "/inner/mq/assistant/warningMessage")
    void warningMessage(@RequestBody BaseMessage baseMessage);


    @PostMapping(value = "/inner/assistant/mq/approveCallback")
    void approveCallback(@RequestBody ApprovalProcessMqMsg baseMessage);

    @PostMapping(value = "/inner/mq/assistant/generateNotice")
    void generateNotice(@RequestBody AssistantNoticeMqMsg baseMessage);

    @PostMapping(value = "/inner/mq/assistant/uploadBdPatientInfo")
    void uploadBdPatientInfo(@RequestBody BdPatientInfoMqMsg baseMessage);
}
