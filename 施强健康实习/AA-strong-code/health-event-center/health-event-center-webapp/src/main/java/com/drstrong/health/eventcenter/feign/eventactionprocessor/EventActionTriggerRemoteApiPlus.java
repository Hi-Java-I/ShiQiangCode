package com.drstrong.health.eventcenter.feign.eventactionprocessor;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.model.request.trigger.TriggerParamRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/2/13 19:56
 */
@Component
@Slf4j
public class EventActionTriggerRemoteApiPlus {

    @Resource
    private EventActionTriggerRemoteApi eventActionTriggerRemoteApi;

    public Result<Void> trigger(TriggerParamRequest triggerParamRequest) {
        log.info("调用trigger事件成功，param:{}", triggerParamRequest);
        Result<Void> trigger = eventActionTriggerRemoteApi.trigger(triggerParamRequest);
        log.info("调用trigger事件成功，result:{}", trigger);
        return trigger;
    }
}
