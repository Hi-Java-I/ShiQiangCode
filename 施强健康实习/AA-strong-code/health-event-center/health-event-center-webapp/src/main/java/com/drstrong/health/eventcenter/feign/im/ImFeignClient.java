package com.drstrong.health.eventcenter.feign.im;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.AddChatSummaryLogMqMsg;
import com.drstrong.health.common.mq.AuditReadMsg;
import com.drstrong.health.common.mq.BatchSendMessage;
import com.drstrong.health.common.mq.ImMsgDelaySendMqMsg;
import com.drstrong.health.common.mq.MonitoringGroupMqMsg;
import com.drstrong.health.common.mq.NoticeMqMsg;
import com.drstrong.health.common.mq.im.UpdateRecommendInfoMsg;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@FeignClient(name = ServiceNameConstants.HEALTH_IM, url = "${feign.url.im}")
public interface ImFeignClient {

    @PostMapping(value = "/inner/mq/im/addChatSummary")
    void addChatSummary(@RequestBody AddChatSummaryLogMqMsg message);

    @PostMapping(value = "/inner/mq/im/groupNotice24hNotHandle")
    void groupNotice24hNotHandle(@RequestBody NoticeMqMsg message);

    @PostMapping(value = "/inner/mq/im/batchSendMessage")
    void batchSendMessage(@RequestBody BatchSendMessage message);

    @PostMapping(value = "/inner/mq/im/sendDelayMsg")
    void sendDelayMsg(@RequestBody ImMsgDelaySendMqMsg imMsgDelaySendMqMsg);

    /**
     * 审核通过后查看话术一是否已读，
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/im/hasReadOrSendAgain")
    void hasReadOrSendAgain(@RequestBody AuditReadMsg message);

    @PostMapping(value = "/inner/mq/im/monitoringGroupMsg")
    void monitoringGroupMsg(@RequestBody MonitoringGroupMqMsg message);


    @PostMapping(value = "/inner/mq/im/messages/updateWaitAuditRecommendMsgInfo")
    Result<Void> updateWaitAuditRecommendMsgInfo(@RequestBody UpdateRecommendInfoMsg updateRecommendInfoMsg);
}
