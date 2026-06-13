package com.drstrong.health.eventcenter.feign.consumer;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.BaseMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/3
 */
@FeignClient(name = ServiceNameConstants.HEALTH_IM_CONSUMER, url = "${feign.url.consumer}")
public interface ConsumerFeignClient {

    @PostMapping(value = "/inner/mq/consumer/afterSend")
    void afterSend(@RequestBody BaseMessage message);

    @PostMapping(value = "/inner/mq/consumer/imFile")
    void imFile(@RequestBody BaseMessage message);

}
