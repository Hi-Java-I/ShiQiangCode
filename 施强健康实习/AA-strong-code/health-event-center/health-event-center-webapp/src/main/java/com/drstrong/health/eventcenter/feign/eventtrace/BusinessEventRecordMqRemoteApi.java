package com.drstrong.health.eventcenter.feign.eventtrace;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import com.drstrong.health.eventtrace.mq.model.GeneralMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 业务事件记录mq远程接口
 *
 * @Author ：leonis wu
 * @Date ： Created in 13:31 2024/8/31
 * @Description：业务事件记录mq远程接口
 * @Modified By：
 */
@FeignClient(name = "health-event-trace", path="/inner/business/event-record/mq", contextId = "eventTrace", url = "${health-event-trace.url:}")
public interface BusinessEventRecordMqRemoteApi {

    /**
     * 埋点服务消费消息
     * @param message
     * @return
     */
    @PostMapping(value = "/consumer")
    Result<BusinessEventRecordResponse> consumerBusinessEventRecordMsg(@RequestBody GeneralMessage message);
}
