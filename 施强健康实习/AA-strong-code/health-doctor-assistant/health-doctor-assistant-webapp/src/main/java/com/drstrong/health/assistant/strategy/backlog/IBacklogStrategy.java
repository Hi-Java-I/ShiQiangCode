package com.drstrong.health.assistant.strategy.backlog;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;

/**
 * @author xushaohua
 * @since 2022/7/5
 * 策略模式
 */
public interface IBacklogStrategy {

    /**
     * 预约相关待办处理
     * @param request
     * @return
     */
    Result<Void> handle(BacklogMqMsg request);

}
